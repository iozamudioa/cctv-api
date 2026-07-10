package mx.london18.cctv.adapters.out.notification.webhook.transformer;

import mx.london18.cctv.application.notification.model.Notification;

public interface NotificationTransformer {

    String id();

    Object transform(Notification notification);
}
