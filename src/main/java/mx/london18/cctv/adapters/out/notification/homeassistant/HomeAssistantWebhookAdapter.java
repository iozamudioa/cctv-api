package mx.london18.cctv.adapters.out.notification.homeassistant;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.homeassistant.config.HomeAssistantProperties;
import mx.london18.cctv.adapters.out.notification.homeassistant.dto.HomeAssistantImageNotification;
import mx.london18.cctv.adapters.out.notification.homeassistant.dto.HomeAssistantWebhook;
import mx.london18.cctv.application.notification.ports.out.NotificationPort;
import mx.london18.cctv.config.CctvProperties;
import mx.london18.cctv.domain.model.Camera;
import mx.london18.cctv.domain.model.Image;

@Component
@RequiredArgsConstructor
@Slf4j
public class HomeAssistantWebhookAdapter implements NotificationPort {

    private final HomeAssistantProperties homeAssistantProperties;
    private final RestClient restClient;
    private final CctvProperties cctvProperties;


    @Override
    public void notifyImageCreated(Camera camera, Image image) {
        HomeAssistantImageNotification payload = new HomeAssistantImageNotification(camera.code(),
                camera.name(), image.id(), imageUrl(image), image.createdAt().toString());



        HomeAssistantWebhook webhook = homeAssistantProperties.getWebhooks().get(camera.code());

        if (webhook == null) {
            log.warn("No Home Assistant webhook configured for camera '{}'", camera.code());
            return;
        }

        try {
            restClient.post().uri(webhookUrl(webhook)).body(payload).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.error("Error sending notification to Home Assistant for camera '{}': {}",
                    camera.code(), e.getMessage());
        }
    }

    private String imageUrl(Image image) {

        return "%s/api/images/%s".formatted(cctvProperties.getPublicUrl(), image.id());

    }

    private String webhookUrl(HomeAssistantWebhook webhook) {
        return homeAssistantProperties.getUrl() + webhook.getUri();
    }


}
