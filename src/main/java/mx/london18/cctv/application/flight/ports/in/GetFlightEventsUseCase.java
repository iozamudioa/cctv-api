package mx.london18.cctv.application.flight.ports.in;

import java.time.LocalDate;
import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.application.shared.PageResult;

public interface GetFlightEventsUseCase {

    PageResult<FlightView> getFlightEvents(LocalDate date, int page, int size);

}
