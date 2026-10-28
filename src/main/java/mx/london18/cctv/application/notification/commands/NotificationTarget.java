package mx.london18.cctv.application.notification.commands;

import java.util.Map;

public record NotificationTarget(String integrationId, Map<String, Object> recipient) {
}
