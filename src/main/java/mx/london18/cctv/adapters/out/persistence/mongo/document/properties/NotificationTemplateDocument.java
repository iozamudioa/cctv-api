package mx.london18.cctv.adapters.out.persistence.mongo.document.properties;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "config_notification_templates")
public record NotificationTemplateDocument(
        @Id String id,
        String title,
        String message) {
}
