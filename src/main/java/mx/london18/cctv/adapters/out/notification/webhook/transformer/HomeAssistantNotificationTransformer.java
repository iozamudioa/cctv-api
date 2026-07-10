package mx.london18.cctv.adapters.out.notification.webhook.transformer;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.webhook.dto.HomeAssistantImageNotification;
import mx.london18.cctv.application.image.event.ImageCreatedEvent;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.config.CctvProperties;
import mx.london18.cctv.domain.model.Image;

@Component
@RequiredArgsConstructor
@Slf4j
public class HomeAssistantNotificationTransformer implements NotificationTransformer {

    private final CctvProperties cctvProperties;

    @Override
    public String id() {
        return "homeassistant";
    }

    @Override
    public Object transform(Notification notification) {
        return switch (notification.type()) {
            case "image-created" -> imageCreated(notification);
            default -> notification;
        };
    }

    private HomeAssistantImageNotification imageCreated(Notification notification) {
        ImageCreatedEvent event = (ImageCreatedEvent) notification.payload();
        return new HomeAssistantImageNotification(event.camera().code(), event.camera().name(),
                event.image().id(), imageUrl(event.image()), event.image().createdAt().toString());
    }

    private String imageUrl(Image image) {

        return "%s/api/images/%s".formatted(cctvProperties.getPublicUrl(), image.id());

    }

}
