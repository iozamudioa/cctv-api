package mx.london18.cctv.adapters.out.notification.engine.validation;

import java.util.Map;
import org.instancio.Instancio;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.notification.engine.NotificationTemplateEngine;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.model.NotificationEvent;
import mx.london18.cctv.application.notification.ports.out.NotificationExpressionValidator;
import mx.london18.cctv.domain.exception.InvalidNotifierExpressionException;

@Component
@RequiredArgsConstructor
public class SpelNotificationExpressionValidator implements NotificationExpressionValidator {

    private final NotificationEventTypeRegistry eventTypeRegistry;
    private final NotificationTemplateEngine templateEngine;

    @Override
    public void validate(String notificationType, Map<String, String> payload) {

        if (payload == null || payload.isEmpty()) {
            return;
        }

        Class<? extends NotificationEvent> eventType = eventTypeRegistry.get(notificationType);

        NotificationEvent dummyEvent = Instancio.create(eventType);

        Notification dummyNotification = new Notification(notificationType, dummyEvent);

        try {

            templateEngine.render(dummyNotification, payload);

        } catch (Exception exception) {

            throw new InvalidNotifierExpressionException(exception.getMessage(), exception);
        }
    }


}
