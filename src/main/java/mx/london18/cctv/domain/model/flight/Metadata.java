package mx.london18.cctv.domain.model.flight;

import java.time.Instant;

public record Metadata(

        Boolean heavyAircraft,

        Boolean americaAircraft,

        Boolean militaryAircraft,

        Integer speedKmh,

        Integer altitudeMts,

        Instant detectedAt,

        Instant lastDetectedAt

) {

    public Metadata setLastDetectedAt(Metadata metadata, Instant lastDetectedAt) {
        return new Metadata(metadata.heavyAircraft(), metadata.americaAircraft(),
                metadata.militaryAircraft(), metadata.speedKmh(), metadata.altitudeMts(),
                metadata.detectedAt(), lastDetectedAt);
    }

}
