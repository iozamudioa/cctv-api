package mx.london18.cctv.application.notification.ports.out;

import mx.london18.cctv.application.notification.model.Notification;

public interface NotificationPublisher {

    void publish(Notification notification);

}
