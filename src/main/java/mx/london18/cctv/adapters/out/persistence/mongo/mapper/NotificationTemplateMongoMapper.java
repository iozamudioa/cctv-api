package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.properties.NotificationTemplateDocument;
import mx.london18.cctv.domain.model.configuration.NotificationTemplate;

@Component
public class NotificationTemplateMongoMapper {

    public NotificationTemplate toDomain(NotificationTemplateDocument document) {
        return new NotificationTemplate(document.id(), document.title(), document.message());
    }
}
