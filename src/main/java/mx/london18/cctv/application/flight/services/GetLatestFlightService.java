package mx.london18.cctv.application.flight.services;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.flight.ports.in.GetLatestFlightUseCase;
import mx.london18.cctv.application.flight.ports.out.FlightRepositoryPort;
import mx.london18.cctv.domain.exception.FlightNotFoundException;
import mx.london18.cctv.domain.model.Flight;

@RequiredArgsConstructor
@Service
public class GetLatestFlightService implements GetLatestFlightUseCase {

    private final FlightRepositoryPort flightRepositoryPort;

    @Override
    public Flight getLatest() {
        return flightRepositoryPort.getLatestFlight()
                .orElseThrow(() -> new FlightNotFoundException("Latest flight not found"));
    }

}
