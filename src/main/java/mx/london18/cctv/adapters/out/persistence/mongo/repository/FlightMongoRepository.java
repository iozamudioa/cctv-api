package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.FlightDocument;

public interface FlightMongoRepository extends MongoRepository<FlightDocument, String> {

    Optional<FlightDocument> findTopByOrderByTimestampDesc();

    Page<FlightDocument> findAllByOrderByTimestampDesc(Pageable pageable);

    Page<FlightDocument> findByTimestampBetween(Instant from, Instant to, Pageable pageable);

}
