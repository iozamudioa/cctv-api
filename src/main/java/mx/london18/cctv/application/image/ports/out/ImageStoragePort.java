package mx.london18.cctv.application.image.ports.out;

import java.io.IOException;
import org.springframework.core.io.Resource;
import mx.london18.cctv.domain.model.Image;

public interface ImageStoragePort {

    Resource read(Image image) throws IOException;

}
