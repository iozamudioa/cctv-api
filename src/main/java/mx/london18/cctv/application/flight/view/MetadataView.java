package mx.london18.cctv.application.flight.view;

import java.time.Instant;

public record MetadataView(

                Boolean heavyAircraft,

                Boolean americaAircraft,

                Boolean militaryAircraft,

                Integer speedKmh,

                Integer altitudeMts,

                Instant detectedAt) {

}
