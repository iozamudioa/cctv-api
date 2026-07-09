package mx.london18.cctv.domain.exception;

public class FlightNotFoundException extends RuntimeException {

    public FlightNotFoundException(String flightCode) {
        super("Flight not found code: " + flightCode);
    }

    public FlightNotFoundException() {
        super("Flight not found");
    }

}

