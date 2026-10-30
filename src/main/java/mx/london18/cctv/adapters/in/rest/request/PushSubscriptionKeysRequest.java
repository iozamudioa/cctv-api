package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.constraints.NotBlank;

public record PushSubscriptionKeysRequest(
        @NotBlank String p256dh,
        @NotBlank String auth) {
}

