package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import mx.london18.cctv.application.notification.model.ClientMetadata;
import mx.london18.cctv.application.notification.model.DeviceMetadata;

/** Optional metadata; old clients may continue sending only appId, endpoint and keys. */
public record RegisterPushSubscriptionRequest(
        @NotBlank String appId,
        @NotBlank String endpoint,
        @NotNull @Valid PushSubscriptionKeysRequest keys,
        DeviceMetadata device,
        ClientMetadata client,
        String externalUserId) {
}
