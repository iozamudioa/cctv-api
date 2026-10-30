package mx.london18.cctv.adapters.out.persistence.mongo.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import mx.london18.cctv.application.notification.model.ClientMetadata;
import mx.london18.cctv.application.notification.model.DeviceMetadata;
import mx.london18.cctv.application.notification.model.PushDeliveryStatus;

@Document(collection = "push_subscriptions")
@CompoundIndexes({
    @CompoundIndex(name = "push_app_device_idx", def = "{'appId': 1, 'device.deviceId': 1}"),
    @CompoundIndex(name = "push_app_owner_idx", def = "{'appId': 1, 'externalUserId': 1}"),
    @CompoundIndex(name = "push_app_origin_idx", def = "{'appId': 1, 'client.origin': 1}")
})
public record PushSubscriptionDocument(
        @Id String subscriberKey,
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
}
