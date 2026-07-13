package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

public record FlightInfoDocument(

        String flightNumber,

        String callsign,

        AirlineDocument airline) {

}
