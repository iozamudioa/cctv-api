package mx.london18.cctv.domain.model.flight;

import java.time.Instant;

public record Times(

        Instant scheduledDeparture,

        Instant estimatedDeparture,

        Instant realDeparture,

        Instant scheduledArrival,

        Instant estimatedArrival,

        Instant realArrival) {

}
