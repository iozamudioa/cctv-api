package mx.london18.cctv.adapters.out.notification.webhook.transformer;

import org.springframework.stereotype.Component;
import mx.london18.cctv.application.notification.model.Notification;

@Component
public class GenericNotificationTransformer implements NotificationTransformer {

    @Override
    public String id() {
        return "generic";
    }

    @Override
    public Object transform(Notification notification) {
        return notification;
    }

}
