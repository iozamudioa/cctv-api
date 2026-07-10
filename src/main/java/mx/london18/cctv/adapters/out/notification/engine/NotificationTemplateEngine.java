package mx.london18.cctv.adapters.out.notification.engine;

import mx.london18.cctv.application.notification.model.Notification;

public interface NotificationTemplateEngine {

    Object render(Notification notification, Object template);

    <T> T evaluate(Notification notification, Object expression, Class<T> targetType);

    Object interpolate(Notification notification, String template);

}
