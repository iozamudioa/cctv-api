package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterPushSubscriptionRequest(
        @NotBlank String appId,
        @NotBlank String endpoint,
        @NotNull @Valid PushSubscriptionKeysRequest keys) {
}

