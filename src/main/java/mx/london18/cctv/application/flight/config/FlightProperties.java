package mx.london18.cctv.application.flight.config;

import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "flight")
public record FlightProperties(

                Set<String> americaAircraftRegistrations,

                Set<String> heavyAircraftCodes,

                Set<String> militaryAircraftCodes,

                String version

) {
}
