package mx.london18.cctv.adapters.out.flight.planespotters.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "planespotters")
public record PlanespottersProperties(

        String baseUrl, String userAgent) {
}
