package mx.london18.cctv.application.flight.services;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.flight.mapper.FlightViewMapper;
import mx.london18.cctv.application.flight.ports.in.GetLatestFlightUseCase;
import mx.london18.cctv.application.flight.ports.out.FlightRepositoryPort;
import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.domain.exception.FlightNotFoundException;

@RequiredArgsConstructor
@Service
public class GetLatestFlightService implements GetLatestFlightUseCase {

    private final FlightRepositoryPort flightRepositoryPort;
    private final FlightViewMapper flightMapper;

    @Override
    public FlightView getLatest() {
        return flightRepositoryPort.getLatestFlight().map(flightMapper::toView)
                .orElseThrow(() -> new FlightNotFoundException("Latest flight not found"));
    }

}
