package mx.london18.cctv.adapters.out.notification.channel.websocket;

import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.application.notification.model.Delivery;

@RequiredArgsConstructor
@Component
@Slf4j
public class WebSocketNotificationChannel implements ChannelAdapter {

    private static final String CHANNEL_ID = "websocket";
    private static final String DEFAULT_TOPIC = "/topic/default";

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public String type() {
        return CHANNEL_ID;
    }

    @Override
    public void send(Delivery delivery) {
        Map<String, Object> configuration = delivery.configuration();
        String configuredTopic = (String) configuration.get(NotificationConfigurationKeys.TOPIC);
        if (configuredTopic == null || configuredTopic.isBlank()) {
            configuredTopic = DEFAULT_TOPIC;
        }

        String topic = configuredTopic;
        Object requestedValue = delivery.destination();
        if (requestedValue == null) {
            Object legacyRecipient = configuration.get(NotificationConfigurationKeys.RECIPIENT);
            if (legacyRecipient instanceof Map<?, ?> recipient) {
                requestedValue = recipient.get(NotificationConfigurationKeys.TOPIC);
            }
        }
        if (requestedValue != null) {
            if (!(requestedValue instanceof String requestedTopic)
                    || !requestedTopic.startsWith("/topic/")) {
                throw new IllegalArgumentException("Invalid websocket destination");
            }

            String allowedPrefix = (String) configuration.get(
                    NotificationConfigurationKeys.ALLOWED_TOPIC_PREFIX);
            boolean sameAsConfigured = requestedTopic.equals(configuredTopic);
            boolean matchesAllowedPrefix = allowedPrefix != null
                    && allowedPrefix.startsWith("/topic/")
                    && allowedPrefix.endsWith("/")
                    && requestedTopic.startsWith(allowedPrefix);

            if (!sameAsConfigured && !matchesAllowedPrefix) {
                throw new IllegalArgumentException(
                        "WebSocket recipient.topic is not allowed by the integration");
            }
            topic = requestedTopic;
        }

        log.info("Broadcasting notification '{} -> {}' to topic '{}'",
                delivery.integrationId(), CHANNEL_ID, topic);
        messagingTemplate.convertAndSend(topic, delivery.payload());
    }
}
