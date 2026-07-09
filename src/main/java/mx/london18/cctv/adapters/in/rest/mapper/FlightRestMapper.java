package mx.london18.cctv.adapters.in.rest.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.in.rest.request.RegisterFlightRequest;
import mx.london18.cctv.application.flight.command.RegisterFlightCommand;

@Component
public class FlightRestMapper {

    public RegisterFlightCommand toCommand(RegisterFlightRequest request) {

        return new RegisterFlightCommand(request.airline(), request.altitude(), request.callsign(),
                request.destination(), request.destinationCountryCode(), request.destinationName(),
                request.distance(), request.flightNumber(), request.id(),
                request.isAmericaAircraft(), request.isHeavy(), request.model(), request.origin(),
                request.originCountryCode(), request.originName(), request.photo(),
                request.registration(), request.speed(), request.timestamp().toInstant(),
                request.uri());
    }

}
