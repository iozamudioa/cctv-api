package mx.london18.cctv.application.image.services;

import java.nio.file.Path;
import java.time.Instant;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.camera.ports.out.CameraRepositoryPort;
import mx.london18.cctv.application.image.commands.SaveImageCommand;
import mx.london18.cctv.application.image.event.ImageCreatedEvent;
import mx.london18.cctv.application.image.ports.in.SaveImageUseCase;
import mx.london18.cctv.application.image.ports.out.ImageRepositoryPort;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;
import mx.london18.cctv.config.CctvProperties;
import mx.london18.cctv.domain.exception.CameraNotFoundException;
import mx.london18.cctv.domain.model.Camera;
import mx.london18.cctv.domain.model.Image;
import mx.london18.cctv.domain.model.ImageLocation;


@RequiredArgsConstructor
@Service
public class SaveImageService implements SaveImageUseCase {

    private final ImageRepositoryPort imageRepositoryPort;
    private final CameraRepositoryPort cameraRepositoryPort;
    private final CctvProperties cctvProperties;

    private final String IMAGE_CREATED_NOTIFICATION_TYPE = "image-created";
    private final NotificationPublisher notificationPublisher;

    @Override
    public Image save(SaveImageCommand command) {

        Camera camera = cameraRepositoryPort.findByCode(command.cameraCode())
                .orElseThrow(() -> new CameraNotFoundException(command.cameraCode()));
        Path path = Path.of(command.absolutePath());

        ImageLocation location =
                new ImageLocation(path.getParent().toString(), path.getFileName().toString());

        Image image = new Image(null, camera.id(), location, Instant.now());

        image = imageRepositoryPort.save(image);

        ImageCreatedEvent event = new ImageCreatedEvent(camera.code(), camera.name(), image.id(),
                imageUrl(image), image.createdAt().toString());

        notificationPublisher.publish(new Notification(IMAGE_CREATED_NOTIFICATION_TYPE, event));
        return image;
    }

    private String imageUrl(Image image) {

        return "%s/api/images/%s".formatted(cctvProperties.getPublicUrl(), image.id());

    }

}
