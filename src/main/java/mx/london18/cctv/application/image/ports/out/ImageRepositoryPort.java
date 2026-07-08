package mx.london18.cctv.application.image.ports.out;

import mx.london18.cctv.domain.model.Image;

public interface ImageRepositoryPort {

    Image save(Image image);

}
