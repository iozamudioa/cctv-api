package mx.london18.cctv.application.image.event;

import mx.london18.cctv.application.notification.model.NotificationEvent;

public record ImageCreatedEvent(String cameraCode, String cameraName, String imageId,
        String imageUrl, String createdAt) implements NotificationEvent {

}
