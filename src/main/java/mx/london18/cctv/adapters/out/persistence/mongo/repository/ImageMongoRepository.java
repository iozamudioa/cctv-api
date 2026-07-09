package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import mx.london18.cctv.adapters.out.persistence.mongo.document.ImageDocument;

public interface ImageMongoRepository extends MongoRepository<ImageDocument, String> {

  Optional<ImageDocument> findFirstByCameraIdOrderByCreatedAtDesc(String cameraId);

  Page<ImageDocument> findByCameraIdOrderByCreatedAtDesc(String cameraId, Pageable pageable);

  @Query("""
      {
        "cameraId": ?0,
        "createdAt": {
          "$gte": ?1,
          "$lt": ?2
        }
      }
      """)
  Page<ImageDocument> findEventsByCameraIdAndDate(String cameraId, Instant from, Instant to,
      Pageable pageable);
}
