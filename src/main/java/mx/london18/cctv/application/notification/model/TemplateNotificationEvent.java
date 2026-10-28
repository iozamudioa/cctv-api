package mx.london18.cctv.application.notification.model;

import java.util.Map;

/**
 * SpEL context for template-driven direct notifications.
 * Not annotated with @NotificationType: this is not a published business event.
 */
public record TemplateNotificationEvent(Map<String, Object> metadata)
        implements NotificationEvent {
}
