package mx.london18.cctv.adapters.in.rest.mapper;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.in.rest.request.RegisterFlightRequest;
import mx.london18.cctv.adapters.in.rest.response.FlightEventResponse;
import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.domain.model.Flight;

@Component
public class FlightRestMapper {

        private final DateTimeFormatter FORMATTER_DDMMYY =
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        public RegisterFlightCommand toCommand(RegisterFlightRequest request) {

                return new RegisterFlightCommand(request.aircraftCode(), request.airline(),
                                request.altitude(), request.callsign(), request.destination(),
                                request.destinationCountryCode(), request.destinationName(),
                                request.distance(), request.flightNumber(), request.id(),
                                request.isAmericaAircraft(), request.isHeavy(), request.model(),
                                request.origin(), request.originCountryCode(), request.originName(),
                                request.photo(), request.registration(), request.speed(),
                                request.timestamp().toInstant(), request.uri());
        }

        public FlightEventResponse toResponse(Flight flight) {

                String displayTime = flight.timestamp().atZone(ZoneId.systemDefault())
                                .format(FORMATTER_DDMMYY);

                String desktopUri = flight.uri() != null
                                ? flight.uri().replace("fr24", "www.flightradar24")
                                : null;
                return new FlightEventResponse(flight.aircraftCode(), flight.airline(),
                                flight.altitude(), flight.callsign(), flight.destination(),
                                flight.destinationCountryCode(), flight.destinationName(),
                                flight.distance(), flight.flightNumber(), flight.idFlightRadar(),
                                flight.isAmericaAircraft(), flight.isHeavy(), flight.model(),
                                flight.origin(), flight.originCountryCode(), flight.originName(),
                                flight.photo(), flight.registration(), flight.speed(), displayTime,
                                flight.uri(), desktopUri);
        }

}
