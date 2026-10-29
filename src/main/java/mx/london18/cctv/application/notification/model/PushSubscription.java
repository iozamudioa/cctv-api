package mx.london18.cctv.application.notification.model;

import java.time.Instant;

/** A browser push subscription addressed by an opaque, stable subscriberKey. */
public record PushSubscription(
        String subscriberKey,
        String appId,
        String endpoint,
        String p256dh,
        String auth,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {

    public PushSubscription deactivate(Instant now) {
        return new PushSubscription(subscriberKey, appId, endpoint, p256dh, auth,
                false, createdAt, now);
    }
}

