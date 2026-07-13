package mx.london18.cctv.application.flight.view;

import mx.london18.cctv.domain.model.flight.Airline;

public record InfoView(

        String flightNumber,

        String callsign,

        Airline airline) {

}
