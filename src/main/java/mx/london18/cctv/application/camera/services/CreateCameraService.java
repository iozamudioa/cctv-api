package mx.london18.cctv.application.camera.services;

import java.util.Optional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.camera.commands.CreateCameraCommand;
import mx.london18.cctv.application.camera.ports.in.CreateCameraUseCase;
import mx.london18.cctv.application.camera.ports.out.CameraRepositoryPort;
import mx.london18.cctv.domain.model.Camera;

@Service
@RequiredArgsConstructor
public class CreateCameraService implements CreateCameraUseCase {

    private final CameraRepositoryPort cameraRepositoryPort;

    @Override
    public Camera create(CreateCameraCommand command) {
        Optional<Camera> existingCamera = cameraRepositoryPort.findByCode(command.code());
        if (existingCamera.isPresent()) {
            throw new IllegalArgumentException(
                    "Camera with code " + command.code() + " already exists");
        }
        Camera camera = new Camera(null, command.code(), command.name(), true);
        return cameraRepositoryPort.save(camera);
    }

}
