package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

import java.time.Instant;

public record FlightMetadataDocument(Boolean heavyAircraft, Boolean americaAircraft,
        Boolean militaryAircraft, Integer speedKmh, Integer altitudeMts, Instant detectedAt,
        Instant lastDetectedAt) {

}
