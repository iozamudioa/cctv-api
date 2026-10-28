package mx.london18.cctv.adapters.out.notification.engine;

import java.util.Map;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.model.TemplateNotificationEvent;
import mx.london18.cctv.application.notification.ports.out.NotificationTextRenderer;

@Component
@RequiredArgsConstructor
public class SpelNotificationTextRenderer implements NotificationTextRenderer {

    private final SpelNotificationTemplateEngine templateEngine;

    @Override
    public String render(String expression, Map<String, Object> metadata) {
        if (expression == null) {
            return null;
        }

        Notification notification = new Notification(new TemplateNotificationEvent(metadata));
        return templateEngine.evaluate(notification, expression, String.class);
    }
}
