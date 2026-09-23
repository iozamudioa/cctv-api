package mx.london18.cctv.adapters.out.persistence.mongo.document.properties;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import mx.london18.cctv.domain.model.configuration.DeliveryTemplate;

@Document(collection = "config_channel_notifiers")
public record NotifierDocument(

        @Id String id,

        String notificationType,

        String integrationId,

        Boolean enabled,

        String schedule,

        DeliveryTemplate deliveryTemplate) {

}
