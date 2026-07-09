package mx.london18.cctv.application.image.ports.out;

import java.time.LocalDate;
import java.util.Optional;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Image;

public interface ImageRepositoryPort {

    Image save(Image image);

    Optional<Image> findById(String id);

    Optional<Image> findLatestByCameraId(String cameraId);

    PageResult<Image> findByCameraId(String cameraId, LocalDate date, int page, int size);

}
