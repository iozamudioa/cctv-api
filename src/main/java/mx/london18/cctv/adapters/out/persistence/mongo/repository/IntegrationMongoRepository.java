package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.properties.IntegrationDocument;

public interface IntegrationMongoRepository extends MongoRepository<IntegrationDocument, String> {

}
