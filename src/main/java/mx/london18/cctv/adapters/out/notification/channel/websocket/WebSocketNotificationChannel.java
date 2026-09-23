package mx.london18.cctv.adapters.out.notification.channel.websocket;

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

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public String type() {
        return CHANNEL_ID;
    }

    @Override
    public void publish(Delivery delivery) {

        String topic = (String) delivery.configuration().get(NotificationConfigurationKeys.TOPIC);

        if (topic == null || topic.isEmpty()) {
            topic = "/topic/default";
        }

        Object payload = delivery.payload();

        log.info("Broadcasting notification '{} - {} -> {}' to topic '{}'",
                delivery.integrationId(), delivery.notifierId(), CHANNEL_ID, topic);

        messagingTemplate.convertAndSend(topic, payload);


    }

}
