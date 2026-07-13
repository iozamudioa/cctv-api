package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

import java.time.Instant;

public record FlightTimesDocument(Instant scheduledDeparture, Instant estimatedDeparture,
        Instant realDeparture, Instant scheduledArrival, Instant estimatedArrival,
        Instant realArrival) {

}
