package mx.london18.cctv.adapters.out.notification.log;

import java.util.Map;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.NotificationChannel;
import mx.london18.cctv.application.notification.model.Notification;

@Component
@Slf4j
public class LogNotificationChannel implements NotificationChannel {

    @Override
    public String id() {
        return "log";
    }

    @Override
    public void publish(Notification notification, Map<String, Object> configuration) {
        log.info("Publishing '{}' through Log", notification.type());
    }

}
