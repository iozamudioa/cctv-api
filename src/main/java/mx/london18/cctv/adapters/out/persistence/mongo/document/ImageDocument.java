package mx.london18.cctv.adapters.out.persistence.mongo.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import mx.london18.cctv.domain.model.ImageLocation;

@Document(collection = "images")
public record ImageDocument(

                @Id String id, String cameraId, ImageLocation location, Instant createdAt

) {

}
