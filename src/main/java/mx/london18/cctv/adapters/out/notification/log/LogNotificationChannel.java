package mx.london18.cctv.adapters.out.notification.log;

import java.util.Map;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.adapters.out.notification.engine.NotificationTemplateEngine;
import mx.london18.cctv.application.notification.model.Notification;

@Component
@Slf4j
@RequiredArgsConstructor
public class LogNotificationChannel implements ChannelAdapter {

    private final NotificationTemplateEngine engine;

    @Override
    public String type() {
        return "log";
    }

    @Override
    public void publish(String channelName, Notification notification,
            Map<String, Object> configuration) {

        Object configuredPayload = configuration.get(NotificationConfigurationKeys.PAYLOAD);

        if (configuredPayload == null) {
            log.info("Notification: {}", notification);
            return;
        }

        if (!(configuredPayload instanceof String template)) {
            throw new IllegalArgumentException("Log channel payload must be a string template");
        }

        String message = engine.interpolate(notification, template).toString();

        log.info("{}", message);


    }

}
