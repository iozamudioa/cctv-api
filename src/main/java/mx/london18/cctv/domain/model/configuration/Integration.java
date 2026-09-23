package mx.london18.cctv.domain.model.configuration;

import java.util.Map;

public record Integration(String id, String channel, Map<String, Object> configuration) {

}
