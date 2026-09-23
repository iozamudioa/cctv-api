package mx.london18.cctv.application.notification.model;

import java.util.Map;

public record Delivery(String notifierId, String integrationId, String channel,
                Map<String, Object> configuration, Object payload) {
}
