package mx.london18.cctv.adapters.in.rest.mapper;

import java.time.Instant;
import org.springframework.stereotype.Component;
import mx.london18.cctv.Utility;
import mx.london18.cctv.adapters.in.rest.request.RegisterFlightRequest;
import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;
import mx.london18.cctv.domain.model.flight.Airline;
import mx.london18.cctv.domain.model.flight.Airport;
import mx.london18.cctv.domain.model.flight.Info;
import mx.london18.cctv.domain.model.flight.Position;
import mx.london18.cctv.domain.model.flight.Times;
import mx.london18.cctv.domain.model.flight.Tracking;

@Component
public class FlightRestMapper {

        public RegisterFlightCommand toCommand(String provider, RegisterFlightRequest request) {

                Airline airline = new Airline(request.airline(), request.airlineShort(),
                                request.airlineIata(), request.airlineIcao());

                Info info = new Info(request.flightNumber(), request.callsign(), airline);

                AircraftPhoto photo = new AircraftPhoto(
                                Utility.normalizeUrl(request.aircraftPhotoLarge()),
                                Utility.normalizeUrl(request.aircraftPhotoMedium()),
                                Utility.normalizeUrl(request.aircraftPhotoSmall()));

                Aircraft aircraft = new Aircraft(request.aircraftCategory(), request.aircraftCode(),
                                request.aircraftIcao24Bit(), request.aircraftModel(),
                                request.aircraftRegistration(), photo);

                Airport origin = new Airport(request.airportOriginCodeIata(),
                                request.airportOriginCodeIcao(), request.airportOriginName(),
                                request.airportOriginCity(), request.airportOriginCountryCode(),
                                request.airportOriginCountryName(), request.airportOriginLatitude(),
                                request.airportOriginLongitude(), request.airportOriginTerminal(),
                                request.airportOriginTimezoneAbbr(),
                                request.airportOriginTimezoneOffset());

                Airport destination = new Airport(request.airportDestinationCodeIata(),
                                request.airportDestinationCodeIcao(),
                                request.airportDestinationName(), request.airportDestinationCity(),
                                request.airportDestinationCountryCode(),
                                request.airportDestinationCountryName(),
                                request.airportDestinationLatitude(),
                                request.airportDestinationLongitude(),
                                request.airportDestinationTerminal(),
                                request.airportDestinationTimezoneAbbr(),
                                request.airportDestinationTimezoneOffset());

                Position position = new Position(request.latitude(), request.longitude(),
                                request.altitude(), request.groundSpeed(), request.verticalSpeed(),
                                request.heading(), request.distance(), request.closestDistance(),
                                request.onGround());

                Times times = new Times(toInstant(request.timeScheduledDeparture()),
                                toInstant(request.timeEstimatedDeparture()),
                                toInstant(request.timeRealDeparture()),
                                toInstant(request.timeScheduledArrival()),
                                toInstant(request.timeEstimatedArrival()),
                                toInstant(request.timeRealArrival()));

                Tracking tracking = new Tracking(request.id(), provider, request.squawk());

                return new RegisterFlightCommand(provider, info, aircraft, origin, destination,
                                position, times, tracking);

        }

        private Instant toInstant(Long epochSeconds) {
                return Utility.fromEpochSeconds(epochSeconds);
        }


}
