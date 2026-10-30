package mx.london18.cctv.application.notification.model;

import java.time.Instant;

/**
 * One PushManager subscription: an address, NOT a physical device.
 * Multiple appIds/origins may legitimately share a logical deviceId.
 */
public record PushSubscription(
        String subscriberKey,
        String appId,
        String endpoint,
        String p256dh,
        String auth,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        DeviceMetadata device,
        ClientMetadata client,
        String externalUserId,
        PushDeliveryStatus status) {

    public PushDeliveryStatus deliveryStatus() {
        return status == null ? PushDeliveryStatus.empty() : status;
    }

    public PushSubscription deactivate(Instant now) {
        return deactivate(now, "REVOKED");
    }

    public PushSubscription deactivate(Instant now, String reason) {
        return withStatus(deliveryStatus().deactivatedAt(now, reason), false, now);
    }

    public PushSubscription pushAccepted(Instant now) {
        return withStatus(deliveryStatus().pushAcceptedAt(now), true, now);
    }

    public PushSubscription pushFailed(Instant now) {
        return withStatus(deliveryStatus().pushFailedAt(now), active, now);
    }

    private PushSubscription withStatus(
            PushDeliveryStatus newStatus, boolean enabled, Instant now) {
        return new PushSubscription(subscriberKey, appId, endpoint, p256dh, auth,
                enabled, createdAt, now, device, client, externalUserId, newStatus);
    }
}
