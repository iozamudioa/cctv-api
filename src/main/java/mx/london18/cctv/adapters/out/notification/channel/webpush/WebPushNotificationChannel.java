package mx.london18.cctv.adapters.out.notification.channel.webpush;

import java.util.Map;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.services.SendWebPushService;

/**
 * Channel adapter: destination is a subscriberKey, the integration selects
 * the appId, and options describe this one notification delivery.
 */
@Component
@RequiredArgsConstructor
public class WebPushNotificationChannel implements ChannelAdapter {

    private final SendWebPushService service;

    @Override
    public String type() {
        return "webpush";
    }

    @Override
    public void send(Delivery delivery) {
        Map<String, Object> configuration = delivery.configuration();
        String appId = configuration.get("appId") instanceof String value ? value : null;
        Map<?, ?> payload = delivery.payload() instanceof Map<?, ?> map ? map : Map.of();

        String title = payload.get("title") instanceof String value ? value : "Raven";
        String message = delivery.payload() instanceof String text
                ? text
                : payload.get("message") instanceof String value ? value : null;

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Web Push message is required");
        }

        // Direct Sender always supplies a destination; event-driven Notifiers
        // may instead resolve one in their rendered delivery configuration.
        String destination = delivery.destination();
        if ((destination == null || destination.isBlank())
                && configuration.get("destination") instanceof String configured) {
            destination = configured;
        }

        service.send(appId, destination, title, message, delivery.options());
    }
}
