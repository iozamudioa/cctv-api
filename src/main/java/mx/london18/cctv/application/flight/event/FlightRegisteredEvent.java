package mx.london18.cctv.application.flight.event;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import mx.london18.cctv.application.notification.model.NotificationEvent;
import mx.london18.cctv.domain.model.Flight;

public record FlightRegisteredEvent(String id, String aircraftCode, String airline, int altitude,
                String callsign, String destination, String destinationCountryCode,
                String destinationName, double distance, String flightNumber, String idFlightRadar,
                boolean isAmericaAircraft, boolean isHeavy, String model, String origin,
                String originCountryCode, String originName, String photo, String registration,
                int speed, String displayTime, String uri, String desktopUri)
                implements NotificationEvent {



        public FlightRegisteredEvent(Flight flight) {
                this(flight.id(), flight.aircraftCode(), flight.airline(), flight.altitude(),
                                flight.callsign(), flight.destination(),
                                flight.destinationCountryCode(), flight.destinationName(),
                                flight.distance(), flight.flightNumber(), flight.idFlightRadar(),
                                flight.isAmericaAircraft(), flight.isHeavy(), flight.model(),
                                flight.origin(), flight.originCountryCode(), flight.originName(),
                                flight.photo(), flight.registration(), flight.speed(),
                                flight.timestamp().atZone(ZoneId.systemDefault()).format(
                                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                                flight.uri(),
                                flight.uri() != null
                                                ? flight.uri().replace("fr24", "www.flightradar24")
                                                : null);
        }



}
