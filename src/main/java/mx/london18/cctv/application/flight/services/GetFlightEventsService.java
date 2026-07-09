package mx.london18.cctv.application.flight.services;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.persistence.mongo.adapter.FlightPersistenceAdapter;
import mx.london18.cctv.application.flight.ports.in.GetFlightEventsUseCase;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Flight;

@RequiredArgsConstructor
@Service
@Slf4j
public class GetFlightEventsService implements GetFlightEventsUseCase {

    private final FlightPersistenceAdapter flightPersistenceAdapter;

    @Override
    public PageResult<Flight> getFlightEvents(LocalDate date, int page, int size) {
        return flightPersistenceAdapter.findAll(date, page, size);
    }

}
