package mx.london18.cctv.application.notification.services;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.Base64;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.commands.RegisterPushSubscriptionCommand;
import mx.london18.cctv.application.notification.commands.FindPushSubscriptionsQuery;
import mx.london18.cctv.application.notification.model.DeviceMetadata;
import mx.london18.cctv.application.notification.model.ClientMetadata;
import mx.london18.cctv.application.notification.model.PushDeliveryStatus;
import mx.london18.cctv.application.notification.config.WebPushSettings;
import mx.london18.cctv.application.notification.model.PushSubscription;
import mx.london18.cctv.application.notification.ports.in.PushSubscriptionUseCase;
import mx.london18.cctv.application.notification.ports.out.PushSubscriptionRepositoryPort;

@Service
@RequiredArgsConstructor
public class PushSubscriptionService implements PushSubscriptionUseCase {

    private static final Pattern APP_ID = Pattern.compile("[A-Za-z0-9._-]{1,100}");
    private final PushSubscriptionRepositoryPort repository;
    private final WebPushSettings settings;

    @Override
    public String register(RegisterPushSubscriptionCommand command) {
        settings.requireConfigured();
        if (command.appId() == null || !APP_ID.matcher(command.appId()).matches()) {
            throw new IllegalArgumentException("Invalid appId");
        }
        validateEndpoint(command.endpoint());
        validateKeys(command.p256dh(), command.auth());

        // SHA-256 of the scoped, browser-generated endpoint is opaque and stable.
        // Re-registering the same endpoint does not create duplicate subscriptions.
        String subscriberKey = makeSubscriberKey(command.appId(), command.endpoint());
        DeviceMetadata device = sanitizeDevice(command.device());
        ClientMetadata client = sanitizeClient(command.client());
        String externalUserId = clean(command.externalUserId(), 120, "externalUserId");

        Instant now = Instant.now();
        PushSubscription existing = repository.findById(subscriberKey).orElse(null);
        Instant createdAt = existing == null ? now : existing.createdAt();
        PushDeliveryStatus status = existing == null
                ? PushDeliveryStatus.empty()
                : existing.deliveryStatus();
        repository.save(new PushSubscription(
                subscriberKey, command.appId(), command.endpoint(), command.p256dh(),
                command.auth(), true, createdAt, now,
                device == null && existing != null ? existing.device() : device,
                client == null && existing != null ? existing.client() : client,
                externalUserId == null && existing != null
                        ? existing.externalUserId() : externalUserId,
                status.registeredAt(now)));
        return subscriberKey;
    }

    @Override
    public void deactivate(String subscriberKey) {
        if (subscriberKey == null || !subscriberKey.matches("sub_[A-Za-z0-9_-]{43}")) {
            throw new IllegalArgumentException("Invalid subscriberKey");
        }
        repository.findById(subscriberKey)
                .ifPresent(subscription -> repository.save(subscription.deactivate(Instant.now())));
    }

    @Override
    public java.util.Optional<PushSubscription> findById(String subscriberKey) {
        if (subscriberKey == null || !subscriberKey.matches("sub_[A-Za-z0-9_-]{43}")) {
            throw new IllegalArgumentException("Invalid subscriberKey");
        }
        return repository.findById(subscriberKey);
    }

    @Override
    public List<PushSubscription> findAll(FindPushSubscriptionsQuery query) {
        String appId = clean(query.appId(), 100, "appId");
        if (appId == null || !APP_ID.matcher(appId).matches()) {
            throw new IllegalArgumentException("appId is required to search subscriptions");
        }
        if (query.page() < 0 || query.page() > 10000
                || query.size() < 1 || query.size() > 100) {
            throw new IllegalArgumentException("page must be 0..10000 and size 1..100");
        }
        return repository.findAll(new FindPushSubscriptionsQuery(appId,
                clean(query.deviceId(), 120, "deviceId"),
                clean(query.externalUserId(), 120, "externalUserId"),
                clean(query.origin(), 250, "origin"),
                query.active(), query.page(), query.size()));
    }

    private DeviceMetadata sanitizeDevice(DeviceMetadata value) {
        if (value == null) {
            return null;
        }
        return new DeviceMetadata(
                clean(value.deviceId(), 120, "device.deviceId"),
                clean(value.installationId(), 120, "device.installationId"),
                clean(value.name(), 120, "device.name"),
                clean(value.alias(), 120, "device.alias"),
                clean(value.type(), 30, "device.type"),
                clean(value.manufacturer(), 80, "device.manufacturer"),
                clean(value.model(), 120, "device.model"),
                clean(value.platform(), 80, "device.platform"),
                clean(value.platformVersion(), 50, "device.platformVersion"),
                clean(value.browser(), 80, "device.browser"),
                clean(value.browserVersion(), 50, "device.browserVersion"));
    }

    private ClientMetadata sanitizeClient(ClientMetadata value) {
        if (value == null) {
            return null;
        }
        String origin = clean(value.origin(), 250, "client.origin");
        if (origin != null) {
            try {
                URI parsed = new URI(origin);
                String scheme = parsed.getScheme();
                boolean secure = "https".equalsIgnoreCase(scheme);
                boolean local = "http".equalsIgnoreCase(scheme)
                        && ("localhost".equalsIgnoreCase(parsed.getHost())
                            || "127.0.0.1".equals(parsed.getHost()));
                if ((!secure && !local) || parsed.getHost() == null
                        || parsed.getUserInfo() != null || parsed.getQuery() != null
                        || parsed.getFragment() != null
                        || (parsed.getPath() != null && !parsed.getPath().isEmpty())
                        || !origin.equals(parsed.getScheme() + "://" + parsed.getRawAuthority())) {
                    throw new IllegalArgumentException("client.origin must be an HTTPS origin");
                }
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("Invalid client.origin", e);
            }
        }
        List<String> tags = new ArrayList<>();
        if (value.tags() != null) {
            if (value.tags().size() > 12) {
                throw new IllegalArgumentException("client.tags allows at most 12 entries");
            }
            for (String tag : value.tags()) {
                String cleanTag = clean(tag, 40, "client.tags");
                if (cleanTag != null && !tags.contains(cleanTag)) {
                    tags.add(cleanTag);
                }
            }
        }
        return new ClientMetadata(origin,
                clean(value.appVersion(), 50, "client.appVersion"), tags);
    }

    private String clean(String value, int maxLength, String name) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength || trimmed.chars()
                .anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Invalid " + name);
        }
        return trimmed;
    }

    private void validateEndpoint(String endpoint) {
        if (endpoint == null || endpoint.length() > 2048) {
            throw new IllegalArgumentException("Invalid push endpoint");
        }
        try {
            URI uri = new URI(endpoint);
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getUserInfo() != null
                    || uri.getFragment() != null
                    || (uri.getPort() != -1 && uri.getPort() != 443)
                    || !settings.allowsHost(uri.getHost())) {
                throw new IllegalArgumentException(
                        "Push endpoint must use HTTPS and an allowed push-service host");
            }
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("Invalid push endpoint URI", exception);
        }
    }

    private void validateKeys(String p256dh, String auth) {
        try {
            byte[] publicKey = Base64.getUrlDecoder().decode(p256dh);
            byte[] secret = Base64.getUrlDecoder().decode(auth);
            if (publicKey.length != 65 || publicKey[0] != 0x04 || secret.length != 16) {
                throw new IllegalArgumentException("Invalid Web Push subscription keys");
            }
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("Invalid Web Push subscription keys", exception);
        }
    }

    private String makeSubscriberKey(String appId, String endpoint) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(appId.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            byte[] hash = digest.digest(endpoint.getBytes(StandardCharsets.UTF_8));
            return "sub_" + Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(Arrays.copyOf(hash, 32));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}

