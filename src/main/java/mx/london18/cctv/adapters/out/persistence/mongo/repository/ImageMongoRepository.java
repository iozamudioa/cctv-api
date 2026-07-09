package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.ImageDocument;

public interface ImageMongoRepository extends MongoRepository<ImageDocument, String> {

    Optional<ImageDocument> findFirstByCameraIdOrderByCreatedAtDesc(String cameraId);

    Page<ImageDocument> findByCameraIdOrderByCreatedAtDesc(String cameraId, Pageable pageable);

    Page<ImageDocument> findByCameraIdAndCreatedAtBetweenOrderByCreatedAtDesc(String cameraId,
            Instant from, Instant to, Pageable pageable);
}
