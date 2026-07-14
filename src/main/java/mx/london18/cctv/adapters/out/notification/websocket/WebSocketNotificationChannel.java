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

@RequiredArgsConstructor
@Component
@Slf4j
public class WebSocketNotificationChannel implements ChannelAdapter {

    private static final String CHANNEL_ID = "websocket";

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationTemplateEngine engine;

    @Override
    public String type() {
        return CHANNEL_ID;
    }

    @Override
    public void publish(String channelName, Notification notification,
            Map<String, Object> configuration) {

        String topic = engine.evaluate(notification,
                configuration.get(NotificationConfigurationKeys.TOPIC), String.class);

        if (topic == null || topic.isEmpty()) {
            topic = "/topic/default";
        }

        Object payload = engine.render(notification,
                configuration.get(NotificationConfigurationKeys.PAYLOAD));

        log.info("Broadcasting notification '{} - {} -> {}' to topic '{}'",
                notification.id().toString(), notification.type(), channelName, topic);

        messagingTemplate.convertAndSend(topic, payload);


    }

}
