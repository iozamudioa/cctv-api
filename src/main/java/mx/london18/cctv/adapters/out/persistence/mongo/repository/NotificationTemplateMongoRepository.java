package mx.london18.cctv.adapters.out.persistence.mongo.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import mx.london18.cctv.adapters.out.persistence.mongo.document.properties.NotificationTemplateDocument;

public interface NotificationTemplateMongoRepository
        extends MongoRepository<NotificationTemplateDocument, String> {
}
