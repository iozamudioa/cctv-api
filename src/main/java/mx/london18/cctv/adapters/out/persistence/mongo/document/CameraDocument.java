package mx.london18.cctv.adapters.out.persistence.mongo.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "cameras")
public record CameraDocument(@Id String id, String code, String name, boolean enabled) {

}
