package mx.london18.cctv.application.notification.model;

import java.time.Instant;

/**
 * Status describes server-side activity only. Provider acceptance is NOT proof
 * that the browser displayed, or the user read, a notification.
 */
public record PushDeliveryStatus(
        Instant lastSeenAt,
        Instant lastPushAttemptAt,
        Instant lastPushAcceptedAt,
        int failureCount,
        Instant deactivatedAt,
        String deactivationReason) {

    public static PushDeliveryStatus empty() {
        return new PushDeliveryStatus(null, null, null, 0, null, null);
    }

    public PushDeliveryStatus registeredAt(Instant at) {
        return new PushDeliveryStatus(at, lastPushAttemptAt, lastPushAcceptedAt,
                failureCount, null, null);
    }

    public PushDeliveryStatus pushAcceptedAt(Instant at) {
        return new PushDeliveryStatus(lastSeenAt, at, at, 0, null, null);
    }

    public PushDeliveryStatus pushFailedAt(Instant at) {
        return new PushDeliveryStatus(lastSeenAt, at, lastPushAcceptedAt,
                failureCount + 1, deactivatedAt, deactivationReason);
    }

    public PushDeliveryStatus deactivatedAt(Instant at, String reason) {
        return new PushDeliveryStatus(lastSeenAt, at, lastPushAcceptedAt,
                failureCount, at, reason);
    }
}
