package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.ImageDocument;
import mx.london18.cctv.domain.model.Image;

@Component
public class ImageMongoMapper {

    public ImageDocument toDocument(Image image) {
        return new ImageDocument(image.id(), image.cameraId(), image.location(), image.createdAt());
    }

    public Image toDomain(ImageDocument document) {
        return new Image(document.id(), document.cameraId(), document.location(),
                document.createdAt());
    }

}
