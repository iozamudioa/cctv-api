package mx.london18.cctv.application.notification.services;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.commands.RegisterPushSubscriptionCommand;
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
        Instant now = Instant.now();
        Instant createdAt = repository.findById(subscriberKey)
                .map(PushSubscription::createdAt).orElse(now);
        repository.save(new PushSubscription(
                subscriberKey, command.appId(), command.endpoint(), command.p256dh(),
                command.auth(), true, createdAt, now));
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

