package mx.london18.cctv.adapters.out.notification.websocket;

import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.adapters.out.notification.engine.NotificationTemplateEngine;
import mx.london18.cctv.application.notification.model.Notification;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@Component
@Slf4j
public class WebSocketNotificationChannel implements ChannelAdapter {

    private static final String CHANNEL_ID = "websocket";

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationTemplateEngine engine;
    private final ObjectMapper objectMapper;

    @Override
    public String id() {
        return CHANNEL_ID;
    }

    @Override
    public void publish(Notification notification, Map<String, Object> configuration) {

        String topic = engine.evaluate(notification,
                configuration.get(NotificationConfigurationKeys.TOPIC), String.class);

        if (topic == null || topic.isEmpty()) {
            topic = "/topic/default";
        }

        Object payload = engine.render(notification,
                configuration.get(NotificationConfigurationKeys.PAYLOAD));

        log.info("Broadcasting notification '{}' to topic '{}'",
                objectMapper.writeValueAsString(payload), topic);

        messagingTemplate.convertAndSend(topic, payload);


    }

}
