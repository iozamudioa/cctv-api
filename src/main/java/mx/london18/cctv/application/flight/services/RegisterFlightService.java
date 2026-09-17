package mx.london18.cctv.application.flight.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.Utility;
import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.application.flight.config.FlightProperties;
import mx.london18.cctv.application.flight.event.FlightRegisteredEvent;
import mx.london18.cctv.application.flight.mapper.FlightViewMapper;
import mx.london18.cctv.application.flight.ports.in.RegisterFlightUseCase;
import mx.london18.cctv.application.flight.ports.in.ResolveAircraftPhotoUseCase;
import mx.london18.cctv.application.flight.ports.out.FlightRepositoryPort;
import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;
import mx.london18.cctv.domain.model.Flight;
import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;
import mx.london18.cctv.domain.model.flight.Airline;
import mx.london18.cctv.domain.model.flight.Metadata;

@Service
@RequiredArgsConstructor
public class RegisterFlightService implements RegisterFlightUseCase {

        private final FlightRepositoryPort flightRepositoryPort;
        private final String FLIGHT_DETECTED_NOTIFICATION_TYPE = "flight-detected";
        private final NotificationPublisher notificationPublisher;
        private final FlightProperties properties;
        private final ResolveAircraftPhotoUseCase resolveAircraftPhotoUseCase;
        private final FlightViewMapper flightMapper;

        private final static String HYPHEN = "-";

        @Override
        public FlightView registerFlight(RegisterFlightCommand command) {

                String id = command.tracking().trackedByDevice() + HYPHEN
                                + command.tracking().externalId();

                Optional<Flight> flightSaved = flightRepositoryPort.getFlightById(id);

                Instant now = Instant.now();

                if (flightSaved.isPresent()) {

                        FlightView flightView = flightMapper.toView(flightSaved.get());
                        Instant detectedAt = flightView.metadata().lastDetectedAt();
                        if (!detectedAt.isAfter(now.minus(1, ChronoUnit.MINUTES))) {

                                Flight flight = flightSaved.get();
                                flight = flight.setMetadata(flight, flight.metadata()
                                                .setLastDetectedAt(flight.metadata(), now));
                                flightView = saveAndSend(flight);
                        }

                        return flightView;
                }

                Metadata metadata = buildMetadata(command, now);

                AircraftPhoto aircraftPhoto =
                                resolveAircraftPhotoUseCase.resolve(command.aircraft());

                Aircraft aircraft = command.aircraft().enrichPhoto(aircraftPhoto);

                Flight flight = new Flight(id, now, now, properties.version(), command, aircraft,
                                metadata);

                return saveAndSend(flight);

        }

        private FlightView saveAndSend(Flight flight) {
                Flight savedFlight = flightRepositoryPort.saveFlight(flight);
                FlightView flightView = flightMapper.toView(savedFlight);
                notificationPublisher.publish(new Notification(FLIGHT_DETECTED_NOTIFICATION_TYPE,
                                new FlightRegisteredEvent(flightView)));

                return flightView;
        }


        private Metadata buildMetadata(RegisterFlightCommand command, Instant detectedAt) {

                boolean heavyAircraft =
                                properties.heavyAircraftCodes().contains(command.aircraft().code());

                boolean americaAircraft = properties.americaAircraftRegistrations()
                                .contains(command.aircraft().registration());

                String callsign = command.info().callsign();

                Airline airline = command.info().airline();

                boolean militaryAircraft = (callsign != null && callsign.startsWith("FAM"))
                                || (airline != null && airline.name() != null
                                                && airline.name().contains("Air Force"))
                                || (properties.militaryAircraftCodes() != null
                                                && properties.militaryAircraftCodes().contains(
                                                                command.aircraft().code()));

                Integer speedKmh = Utility.speedInKmh(command.position().groundSpeed());

                Integer altitudeMts = Utility.altitudeInMeters(command.position().altitude());

                return new Metadata(heavyAircraft, americaAircraft, militaryAircraft, speedKmh,
                                altitudeMts, detectedAt, detectedAt);
        }


}
