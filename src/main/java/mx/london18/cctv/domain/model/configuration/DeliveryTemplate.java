package mx.london18.cctv.domain.model.configuration;

import java.util.Map;

public record DeliveryTemplate(Map<String, Object> configuration, Map<String, String> payload) {

}
