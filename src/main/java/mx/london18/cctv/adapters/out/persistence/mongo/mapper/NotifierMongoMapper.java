package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.properties.NotifierDocument;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
public class NotifierMongoMapper {

    public Notifier toDomain(NotifierDocument document) {
        return new Notifier(document.id(), document.notificationType(), document.enabled(),
                document.schedule(), document.integrationId(), document.deliveryTemplate());
    }

    public NotifierDocument toEntity(Notifier domain) {
        return new NotifierDocument(domain.id(), domain.notificationType(), domain.integrationId(),
                domain.enabled(), domain.schedule(), domain.deliveryTemplate());
    }

}
