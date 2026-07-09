package mx.london18.cctv.application.image.services;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.camera.ports.out.CameraRepositoryPort;
import mx.london18.cctv.application.image.ports.in.GetCameraEventsUseCase;
import mx.london18.cctv.application.image.ports.out.ImageRepositoryPort;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.exception.CameraNotFoundException;
import mx.london18.cctv.domain.model.Camera;
import mx.london18.cctv.domain.model.Image;

@Service
@RequiredArgsConstructor
public class GetCameraEventsService implements GetCameraEventsUseCase {

    private final CameraRepositoryPort cameraRepositoryPort;
    private final ImageRepositoryPort imageRepositoryPort;

    @Override
    public PageResult<Image> getCameraEvents(String cameraCode, LocalDate date, int page,
            int size) {

        Camera camera = cameraRepositoryPort.findByCode(cameraCode)
                .orElseThrow(() -> new CameraNotFoundException("Camera not found"));

        return imageRepositoryPort.findByCameraId(camera.id(), date, page, size);
    }

}
