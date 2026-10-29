package mx.london18.cctv.application.notification.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record Delivery(
        String integrationId,
        String channel,
        Map<String, Object> configuration,
        Object payload,
        String destination,
        Map<String, Object> options) {

    // Existing event-driven notifiers have no explicit destination.
    public Delivery(String integrationId, String channel,
            Map<String, Object> configuration, Object payload) {
        this(integrationId, channel, configuration, payload, null, Map.of());
    }

    public Delivery {
        options = options == null ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(options));
    }
}
