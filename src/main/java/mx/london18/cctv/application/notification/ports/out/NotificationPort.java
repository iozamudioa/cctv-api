package mx.london18.cctv.application.notification.ports.out;

import mx.london18.cctv.domain.model.Camera;
import mx.london18.cctv.domain.model.Image;

public interface NotificationPort {

    void notifyImageCreated(Camera camera, Image image);
}
