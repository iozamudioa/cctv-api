package mx.london18.cctv.application.notification.model;

import java.time.Instant;
import java.util.UUID;

public record Notification(UUID id,

        NotificationEvent event,

        Instant createdAt

) {

    public Notification(NotificationEvent event) {
        this(UUID.randomUUID(), event, Instant.now());
    }

}
