package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.persistence.mongo.document.FlightDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.FlightMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.FlightMongoRepository;
import mx.london18.cctv.application.flight.ports.out.FlightRepositoryPort;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.flight.Flight;

@RequiredArgsConstructor
@Component
@Slf4j
public class FlightPersistenceAdapter implements FlightRepositoryPort {

    private final FlightMongoRepository flightMongoRepository;
    private final FlightMongoMapper flightMongoMapper;

    @Override
    public Flight saveFlight(Flight flight) {
        return flightMongoMapper
                .toDomain(flightMongoRepository.save(flightMongoMapper.toDocument(flight)));
    }

    @Override
    public Optional<Flight> getLatestFlight() {
        return flightMongoRepository.findFirstByOrderByMetadata_LastDetectedAtDesc()
                .map(flightMongoMapper::toDomain);
    }

    @Override
    public PageResult<Flight> findAll(LocalDate date, int page, int size) {

        Page<FlightDocument> result;

        if (date == null) {
            result = flightMongoRepository
                    .findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        } else {

            ZoneId zone = ZoneId.systemDefault();
            Instant from = date.atStartOfDay(zone).toInstant();
            Instant to = date.plusDays(1).atStartOfDay(zone).toInstant();

            log.info("Searching flights from {} to {}", from, to);

            result = flightMongoRepository.findByCreatedAtBetween(from, to, PageRequest.of(page,
                    size, Sort.by(Sort.Direction.DESC, FlightDocument::createdAt)));

        }

        return new PageResult<>(
                result.getContent().stream().map(flightMongoMapper::toDomain).toList(),
                result.getTotalElements(), result.getTotalPages(), result.getNumber(),
                result.getSize(), result.isFirst(), result.isLast(), result.hasNext(),
                result.hasPrevious());

    }

    @Override
    public Optional<Flight> getFlightById(String id) {
        return flightMongoRepository.findById(id).map(flightMongoMapper::toDomain);
    }

}
