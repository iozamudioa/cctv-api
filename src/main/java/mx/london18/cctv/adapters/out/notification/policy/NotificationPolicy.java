package mx.london18.cctv.adapters.out.notification.policy;

import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.domain.model.configuration.Notifier;

public interface NotificationPolicy {

    boolean supports(Notifier notifier);

    boolean allow(Notification notification, Notifier notifier);

}
