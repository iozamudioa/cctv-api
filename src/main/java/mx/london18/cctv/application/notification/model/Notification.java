package mx.london18.cctv.application.notification.model;

import java.time.Instant;
import java.util.UUID;

public record Notification(UUID id,

        String type,

        Object payload,

        Instant createdAt

) {

    public Notification(String type, Object payload) {
        this(UUID.randomUUID(), type, payload, Instant.now());
    }

}
