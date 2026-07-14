package mx.london18.cctv.application.flight.ports.out;

import java.time.LocalDate;
import java.util.Optional;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Flight;

public interface FlightRepositoryPort {

    Flight saveFlight(Flight flight);

    Optional<Flight> getLatestFlight();

    PageResult<Flight> findAll(LocalDate date, int page, int size);

    Boolean existById(String id);

    Optional<Flight> getFlightById(String id);

}
