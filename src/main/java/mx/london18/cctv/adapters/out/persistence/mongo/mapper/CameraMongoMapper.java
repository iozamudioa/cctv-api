package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.CameraDocument;
import mx.london18.cctv.domain.model.Camera;

@Component
public class CameraMongoMapper {

    public CameraDocument toDocument(Camera camera) {
        return new CameraDocument(camera.id(), camera.code(), camera.name(), camera.enabled());
    }

    public Camera toDomain(CameraDocument document) {
        return new Camera(document.id(), document.code(), document.name(), document.enabled());
    }

}
