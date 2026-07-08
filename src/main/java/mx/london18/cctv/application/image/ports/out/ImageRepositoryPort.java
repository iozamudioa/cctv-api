package mx.london18.cctv.application.image.ports.out;

import java.util.Optional;
import mx.london18.cctv.domain.model.Image;

public interface ImageRepositoryPort {

    Image save(Image image);

    Optional<Image> findById(String id);

    Optional<Image> findLatestByCameraId(String cameraId);

}
