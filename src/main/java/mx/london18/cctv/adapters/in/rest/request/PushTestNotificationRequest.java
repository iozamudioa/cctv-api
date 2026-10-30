package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * One-time browser-initiated demonstration request. Proof is the actual
 * PushSubscription, never the notification server's API key.
 */
public record PushTestNotificationRequest(
        @NotBlank String integrationId,
        @NotBlank String subscriberKey,
        @NotBlank String endpoint,
        @NotNull @Valid PushSubscriptionKeysRequest keys) {
}
