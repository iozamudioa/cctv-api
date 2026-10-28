package mx.london18.cctv.application.notification.commands;

import java.util.List;
import java.util.Map;

public record SendNotificationCommand(
        String id,
        String source,
        String templateId,
        String title,
        String message,
        Map<String, Object> metadata,
        List<NotificationTarget> targets) {
}
