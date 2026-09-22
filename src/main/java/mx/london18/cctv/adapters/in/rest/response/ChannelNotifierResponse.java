package mx.london18.cctv.adapters.in.rest.response;

import java.util.Map;

public record ChannelNotifierResponse(String id, String notificationType, String channel,
        Boolean enabled, String schedule, Map<String, Object> configuration,
        Map<String, String> payload) {

}
