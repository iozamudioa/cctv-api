package mx.london18.cctv.application.image.ports.in;

import org.springframework.core.io.Resource;

public interface GetImageUseCase {

    Resource getById(String id);

}
