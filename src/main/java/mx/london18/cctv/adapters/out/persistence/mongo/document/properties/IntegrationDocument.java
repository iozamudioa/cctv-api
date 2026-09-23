package mx.london18.cctv.adapters.out.persistence.mongo.document.properties;

import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "config_integrations")
public record IntegrationDocument(

        @Id String id,

        String channel,

        Map<String, Object> configuration

) {
}
