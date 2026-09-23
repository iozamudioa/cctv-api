package mx.london18.cctv.adapters.out.notification;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;
import mx.london18.cctv.application.properties.services.NotifierRegistry;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationDispatcher implements NotificationPublisher {

    private final NotifierRegistry notifierRegistry;
    private final NotifierDispatcher notifierDispatcher;

    @Override
    public void publish(Notification notification) {

        List<Notifier> notifiers = notifierRegistry.findByNotificationType(notification.type());

        if (notifiers.isEmpty()) {
            log.debug("No notifiers configured for notification '{}'", notification.type());
            return;
        }

        notifiers.forEach(notifier -> notifierDispatcher.dispatch(notifier, notification));
    }
}
