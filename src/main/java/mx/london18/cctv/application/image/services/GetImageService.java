package mx.london18.cctv.application.image.services;

import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.image.ports.in.GetImageUseCase;
import mx.london18.cctv.application.image.ports.out.ImageRepositoryPort;
import mx.london18.cctv.application.image.ports.out.ImageStoragePort;
import mx.london18.cctv.domain.exception.ImageFileNotFoundException;
import mx.london18.cctv.domain.model.Image;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetImageService implements GetImageUseCase {

    private final ImageRepositoryPort imageRepositoryPort;
    private final ImageStoragePort imageStoragePort;

    @Override
    public Resource getById(String id) {
        Image image = imageRepositoryPort.findById(id)
                .orElseThrow(() -> new ImageFileNotFoundException(id));

        try {
            return imageStoragePort.read(image);
        } catch (IOException e) {
            log.error("No se encotro el recurso ");
            throw new ImageFileNotFoundException(image.id());
        }

    }

}
