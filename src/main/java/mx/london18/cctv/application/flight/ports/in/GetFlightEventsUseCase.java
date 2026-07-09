package mx.london18.cctv.application.flight.ports.in;

import java.time.LocalDate;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Flight;

public interface GetFlightEventsUseCase {

    PageResult<Flight> getFlightEvents(LocalDate date, int page, int size);

}
