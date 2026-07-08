package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.CameraDocument;

public interface CameraMongoRepository extends MongoRepository<CameraDocument, String> {

    Optional<CameraDocument> findByCode(String code);

}
