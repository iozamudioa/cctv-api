package mx.london18.cctv.adapters.out.notification;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.annotation.NotificationType;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.model.NotificationEvent;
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

        NotificationEvent event = notification.event();

        NotificationType annotation = event.getClass().getAnnotation(NotificationType.class);

        if (annotation == null) {
            log.warn("Notification event '{}' does not have a NotificationType annotation",
                    event.getClass().getSimpleName());
            return;
        }

        String notificationType = annotation.value();
        List<Notifier> notifiers = notifierRegistry.findByNotificationType(notificationType);
        notifiers.forEach(notifier -> notifierDispatcher.dispatch(notifier, notification));
    }
}
