package mx.london18.cctv.application.flight.services;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.persistence.mongo.adapter.FlightPersistenceAdapter;
import mx.london18.cctv.application.flight.mapper.FlightViewMapper;
import mx.london18.cctv.application.flight.ports.in.GetFlightEventsUseCase;
import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.flight.Flight;

@RequiredArgsConstructor
@Service
@Slf4j
public class GetFlightEventsService implements GetFlightEventsUseCase {

    private final FlightPersistenceAdapter flightPersistenceAdapter;
    private final FlightViewMapper flightMapper;

    @Override
    public PageResult<FlightView> getFlightEvents(LocalDate date, int page, int size) {

        PageResult<Flight> flights = flightPersistenceAdapter.findAll(date, page, size);

        return new PageResult<>(flights.content().stream().map(flightMapper::toView).toList(),
                flights.totalElements(), flights.totalPages(), flights.page(), flights.size(),
                flights.first(), flights.last(), flights.hasNext(), flights.hasPrevious());
    }

}
