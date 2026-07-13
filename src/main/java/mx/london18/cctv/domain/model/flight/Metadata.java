package mx.london18.cctv.domain.model.flight;

import java.time.Instant;

public record Metadata(

                Boolean heavyAircraft,

                Boolean americaAircraft,

                Boolean militaryAircraft,

                Integer speedKmh,

                Integer altitudeMts,

                Instant detectedAt) {

}
