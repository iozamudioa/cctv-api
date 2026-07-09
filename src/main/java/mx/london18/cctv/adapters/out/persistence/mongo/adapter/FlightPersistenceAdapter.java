package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.FlightMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.FlightMongoRepository;
import mx.london18.cctv.application.flight.ports.out.FlightRepositoryPort;
import mx.london18.cctv.domain.model.Flight;

@RequiredArgsConstructor
@Component
public class FlightPersistenceAdapter implements FlightRepositoryPort {

    private final FlightMongoRepository flightMongoRepository;
    private final FlightMongoMapper flightMongoMapper;

    @Override
    public Flight saveFlight(Flight flight) {
        return flightMongoMapper
                .toDomain(flightMongoRepository.save(flightMongoMapper.toDocument(flight)));
    }

}
