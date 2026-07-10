package mx.london18.cctv.application.flight.services;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.application.flight.event.FlightRegisteredEvent;
import mx.london18.cctv.application.flight.ports.in.RegisterFlightUseCase;
import mx.london18.cctv.application.flight.ports.out.FlightRepositoryPort;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;
import mx.london18.cctv.domain.model.Flight;

@Service
@RequiredArgsConstructor
public class RegisterFlightService implements RegisterFlightUseCase {

    private final FlightRepositoryPort flightRepositoryPort;
    private final String FLIGHT_DETECTED_NOTIFICATION_TYPE = "flight-detected";
    private final NotificationPublisher notificationPublisher;

    @Override
    public Flight registerFlight(RegisterFlightCommand command) {
        Flight flight = new Flight(null, command.aircraftCode(), command.airline(),
                command.altitude(), command.callsign(), command.destination(),
                command.destinationCountryCode(), command.destinationName(), command.distance(),
                command.flightNumber(), command.idFlightRadar(), command.isAmericaAircraft(),
                command.isHeavy(), command.model(), command.origin(), command.originCountryCode(),
                command.originName(), command.photo(), command.registration(), command.speed(),
                command.timestamp(), command.uri());

        flight = flightRepositoryPort.saveFlight(flight);

        notificationPublisher.publish(new Notification(FLIGHT_DETECTED_NOTIFICATION_TYPE,
                new FlightRegisteredEvent(flight)));

        return flight;

    }

}
