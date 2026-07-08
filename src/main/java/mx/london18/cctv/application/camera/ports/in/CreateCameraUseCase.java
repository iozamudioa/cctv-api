package mx.london18.cctv.application.camera.ports.in;

import mx.london18.cctv.application.camera.commands.CreateCameraCommand;
import mx.london18.cctv.domain.model.Camera;

public interface CreateCameraUseCase {

    Camera create(CreateCameraCommand command);

}
