package mx.london18.cctv.application.image.event;

import mx.london18.cctv.application.notification.annotation.NotificationType;
import mx.london18.cctv.application.notification.model.NotificationEvent;

@NotificationType("image-created")
public record ImageCreatedEvent(String cameraCode, String cameraName, String imageId,
                String imageUrl, String createdAt) implements NotificationEvent {

}
