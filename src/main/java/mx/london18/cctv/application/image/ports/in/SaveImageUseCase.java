package mx.london18.cctv.application.image.ports.in;

import mx.london18.cctv.application.image.commands.SaveImageCommand;
import mx.london18.cctv.domain.model.Image;

public interface SaveImageUseCase {

    Image save(SaveImageCommand command);

}
