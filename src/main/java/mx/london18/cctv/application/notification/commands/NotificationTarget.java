package mx.london18.cctv.application.notification.commands;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record NotificationTarget(
        String integrationId,
        String destination,
        Map<String, Object> options) {

    public NotificationTarget {
        options = options == null ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(options));
    }
}
