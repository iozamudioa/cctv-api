package mx.london18.cctv.application.flight.ports.in;

import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.application.flight.view.FlightView;

public interface RegisterFlightUseCase {

    FlightView registerFlight(RegisterFlightCommand command);

}
