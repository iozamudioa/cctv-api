package mx.london18.cctv.application.flight.ports.in;

import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.domain.model.Flight;

public interface RegisterFlightUseCase {

    Flight registerFlight(RegisterFlightCommand command);

}
