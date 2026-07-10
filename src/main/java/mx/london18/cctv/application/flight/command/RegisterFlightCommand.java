package mx.london18.cctv.application.flight.command;

import java.time.Instant;

public record RegisterFlightCommand(String aircraftCode, String airline, int altitude,
                String callsign, String destination, String destinationCountryCode,
                String destinationName, double distance, String flightNumber, String idFlightRadar,
                boolean isAmericaAircraft, boolean isHeavy, String model, String origin,
                String originCountryCode, String originName, String photo, String registration,
                int speed, Instant timestamp, String uri) {

}
