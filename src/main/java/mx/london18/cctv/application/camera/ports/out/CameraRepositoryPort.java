package mx.london18.cctv.application.camera.ports.out;

import java.util.Optional;
import mx.london18.cctv.domain.model.Camera;

public interface CameraRepositoryPort {

    Camera save(Camera camera);

    Optional<Camera> findByCode(String code);

}
