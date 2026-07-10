package mx.london18.cctv.application.image.event;

import mx.london18.cctv.domain.model.Camera;
import mx.london18.cctv.domain.model.Image;

public record ImageCreatedEvent(Camera camera, Image image) {

}
