package mx.london18.cctv.adapters.out.persistence.mongo.document;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("presence_events")
public record PresenceDocument(@Id String id, String person, String type, LocalDateTime occurredAt,
        String source, String zone) {

}
