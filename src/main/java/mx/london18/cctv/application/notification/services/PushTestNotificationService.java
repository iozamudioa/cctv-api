package mx.london18.cctv.application.notification.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.commands.NotificationTarget;
import mx.london18.cctv.application.notification.commands.SendNotificationCommand;
import mx.london18.cctv.application.notification.model.PushSubscription;
import mx.london18.cctv.application.notification.ports.in.SendNotificationUseCase;
import mx.london18.cctv.application.notification.ports.out.PushSubscriptionRepositoryPort;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.model.configuration.Integration;

/**
 * A development-only test route: sends a fixed message exclusively to the
 * browser whose subscription details the caller can present.
 * The normal Sender and ChannelAdapter still perform the actual delivery.
 */
@Service
@RequiredArgsConstructor
public class PushTestNotificationService {

    private static final long MIN_INTERVAL_MS = 60_000L;

    private final PushSubscriptionRepositoryPort subscriptions;
    private final IntegrationRegistry integrationRegistry;
    private final SendNotificationUseCase sender;
    private final ConcurrentHashMap<String, Long> lastSentAt = new ConcurrentHashMap<>();

    /** @return false if the browser has recently requested another test. */
    public boolean test(String integrationId, String subscriberKey, String endpoint,
            String p256dh, String auth) {
        PushSubscription subscription = subscriptions.findById(subscriberKey)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Subscription not registered in Raven"));

        if (!subscription.active()
                || !Objects.equals(subscription.endpoint(), endpoint)
                || !sameSecret(subscription.p256dh(), p256dh)
                || !sameSecret(subscription.auth(), auth)) {
            throw new IllegalArgumentException(
                    "The provided browser subscription does not match Raven's record");
        }

        Integration integration = integrationRegistry.findById(integrationId);
        if (integration == null || !"webpush".equals(integration.channel())
                || integration.configuration() == null
                || !subscription.appId().equals(integration.configuration().get("appId"))) {
            throw new IllegalArgumentException(
                    "Web Push integration does not belong to this subscription");
        }

        long now = System.currentTimeMillis();
        AtomicBoolean allowed = new AtomicBoolean();
        lastSentAt.compute(subscriberKey, (key, previous) -> {
            if (previous == null || now - previous >= MIN_INTERVAL_MS) {
                allowed.set(true);
                return now;
            }
            return previous;
        });
        if (!allowed.get()) {
            return false;
        }

        sender.send(new SendNotificationCommand(
                "raven-webpush-test-" + UUID.randomUUID(),
                "raven-push-test",
                null,
                "🐦‍⬛ Raven | Test Notification",
                "¡Qué tranza, Olda! Este mensaje llegó por Web Push desde Raven.",
                Map.of(),
                List.of(new NotificationTarget(
                        integrationId, subscriberKey,
                        Map.of("url", "/push-test/", "ttl", 300)))));
        return true;
    }

    private boolean sameSecret(String expected, String received) {
        if (expected == null || received == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                received.getBytes(StandardCharsets.UTF_8));
    }
}
