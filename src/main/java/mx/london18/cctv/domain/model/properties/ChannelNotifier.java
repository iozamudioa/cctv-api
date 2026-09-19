package mx.london18.cctv.domain.model.properties;

import java.util.Map;

public record ChannelNotifier(String id, String notificationType, String channel, boolean enabled,
                String schedule, Map<String, Object> configuration, Map<String, String> payload) {

}
