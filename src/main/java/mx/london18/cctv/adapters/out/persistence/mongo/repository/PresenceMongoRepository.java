package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.PresenceDocument;

public interface PresenceMongoRepository extends MongoRepository<PresenceDocument, String> {

    Optional<PresenceDocument> findTopByPersonAndTypeAndZoneOrderByOccurredAtDesc(String person,
            String type, String zone);

}
