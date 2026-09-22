package mx.london18.cctv.application.properties.commands;

import java.util.Map;

public record SaveChannelNotifierCommand(String id, String notificationType, String channel,
        Boolean enabled, String schedule, Map<String, Object> configuration,
        Map<String, String> payload) {

}
