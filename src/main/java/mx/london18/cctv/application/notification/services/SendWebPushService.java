package mx.london18.cctv.application.notification.services;

import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.model.PushSubscription;
import mx.london18.cctv.application.notification.ports.out.PushSubscriptionRepositoryPort;
import mx.london18.cctv.application.notification.ports.out.WebPushSenderPort;

@Service
@RequiredArgsConstructor
@Slf4j
public class SendWebPushService {

    private final PushSubscriptionRepositoryPort repository;
    private final WebPushSenderPort sender;

    public void send(String appId, String subscriberKey, String title, String message,
            Map<String, Object> options) {
        if (appId == null || appId.isBlank()) {
            throw new IllegalArgumentException("Web Push integration must configure appId");
        }
        if (subscriberKey == null || subscriberKey.isBlank()) {
            throw new IllegalArgumentException("Web Push destination is required");
        }
        PushSubscription subscription = repository.findById(subscriberKey)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown Web Push destination"));
        if (!appId.equals(subscription.appId())) {
            throw new IllegalArgumentException("Web Push destination does not belong to appId");
        }
        if (!subscription.active()) {
            log.info("Skipping inactive Web Push destination '{}'", subscriberKey);
            return;
        }
        try {
            boolean expired = sender.send(subscription, title, message,
                    options == null ? Map.of() : options);
            Instant now = Instant.now();
            if (expired) {
                repository.save(subscription.deactivate(now, "EXPIRED"));
                log.info("Deactivated expired Web Push subscription '{}'", subscriberKey);
            } else {
                repository.save(subscription.pushAccepted(now));
            }
        } catch (RuntimeException error) {
            repository.save(subscription.pushFailed(Instant.now()));
            throw error;
        }
    }
}

