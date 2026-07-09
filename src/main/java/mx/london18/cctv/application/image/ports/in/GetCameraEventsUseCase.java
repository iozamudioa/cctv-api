package mx.london18.cctv.application.image.ports.in;

import java.time.LocalDate;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Image;

public interface GetCameraEventsUseCase {

    PageResult<Image> getCameraEvents(String cameraCode, LocalDate date, int page, int size);

}
