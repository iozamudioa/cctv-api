package mx.london18.cctv.application.notification.model;

import java.time.Instant;
import java.util.UUID;

public record Notification(UUID id,

        String type,

        NotificationEvent event,

        Instant createdAt

) {

    public Notification(String type, NotificationEvent event) {
        this(UUID.randomUUID(), type, event, Instant.now());
    }

}
