package mx.london18.cctv.application.flight.view;

import java.time.Instant;

public record TimesView(Instant scheduledDeparture,

        Instant estimatedDeparture,

        Instant realDeparture,

        Instant scheduledArrival,

        Instant estimatedArrival,

        Instant realArrival) {

}
