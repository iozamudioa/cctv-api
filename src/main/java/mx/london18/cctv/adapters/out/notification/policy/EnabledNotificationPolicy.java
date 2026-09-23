package mx.london18.cctv.adapters.out.notification.policy;

import org.springframework.stereotype.Component;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
public class EnabledNotificationPolicy implements NotificationPolicy {

    @Override
    public boolean supports(Notifier notifier) {
        return true;
    }

    @Override
    public boolean allow(Notification notification, Notifier notifier) {
        return notifier.enabled();
    }
}
