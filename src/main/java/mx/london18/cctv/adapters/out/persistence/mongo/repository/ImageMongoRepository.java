package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.ImageDocument;

public interface ImageMongoRepository extends MongoRepository<ImageDocument, String> {

    Optional<ImageDocument> findFirstByCameraIdOrderByCreatedAtDesc(String cameraId);

}
