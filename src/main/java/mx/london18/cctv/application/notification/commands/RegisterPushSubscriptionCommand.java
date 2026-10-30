package mx.london18.cctv.application.notification.commands;

import mx.london18.cctv.application.notification.model.ClientMetadata;
import mx.london18.cctv.application.notification.model.DeviceMetadata;

public record RegisterPushSubscriptionCommand(
        String appId,
        String endpoint,
        String p256dh,
        String auth,
        DeviceMetadata device,
        ClientMetadata client,
        String externalUserId) {
}
