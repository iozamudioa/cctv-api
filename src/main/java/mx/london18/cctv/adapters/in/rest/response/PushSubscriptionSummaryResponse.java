package mx.london18.cctv.adapters.in.rest.response;

import java.time.Instant;
import mx.london18.cctv.application.notification.model.ClientMetadata;
import mx.london18.cctv.application.notification.model.DeviceMetadata;
import mx.london18.cctv.application.notification.model.PushSubscription;

/** Safe administrative read model; never includes endpoint, p256dh or auth. */
public record PushSubscriptionSummaryResponse(
        String subscriberKey,
        String appId,
        DeviceMetadata device,
        ClientMetadata client,
        String externalUserId,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        Instant lastSeenAt,
        Instant lastPushAttemptAt,
        Instant lastPushAcceptedAt,
        int failureCount,
        Instant deactivatedAt,
        String deactivationReason) {

    public static PushSubscriptionSummaryResponse from(PushSubscription value) {
        var status = value.deliveryStatus();
        return new PushSubscriptionSummaryResponse(value.subscriberKey(), value.appId(),
                value.device(), value.client(), value.externalUserId(), value.active(),
                value.createdAt(), value.updatedAt(), status.lastSeenAt(),
                status.lastPushAttemptAt(), status.lastPushAcceptedAt(),
                status.failureCount(), status.deactivatedAt(), status.deactivationReason());
    }
}
