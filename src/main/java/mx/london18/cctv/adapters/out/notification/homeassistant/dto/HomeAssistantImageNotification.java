package mx.london18.cctv.adapters.out.notification.homeassistant.dto;

public record HomeAssistantImageNotification(String cameraCode, String cameraName, String imageId,
        String imageUrl, String createdAt) {

}
