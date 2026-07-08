package mx.london18.cctv.adapters.out.storage.filesystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import mx.london18.cctv.application.image.ports.out.ImageStoragePort;
import mx.london18.cctv.domain.exception.ImageFileNotFoundException;
import mx.london18.cctv.domain.model.Image;

@Component
public class FilesystemImageStorageAdapter implements ImageStoragePort {

    @Override
    public Resource read(Image image) throws IOException {
        Path path = Paths.get(image.location().directory(), image.location().filename());
        if (!Files.exists(path)) {
            throw new ImageFileNotFoundException(path.toString());
        }
        return new UrlResource(path.toUri());
    }

}
