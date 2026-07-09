package mx.london18.cctv.application.flight.ports.out;

import mx.london18.cctv.domain.model.Flight;

public interface FlightRepositoryPort {

    Flight saveFlight(Flight flight);

}
