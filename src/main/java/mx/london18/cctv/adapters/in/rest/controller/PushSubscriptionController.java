package mx.london18.cctv.adapters.in.rest.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import mx.london18.cctv.adapters.in.rest.request.RegisterPushSubscriptionRequest;
import mx.london18.cctv.adapters.in.rest.response.RegisterPushSubscriptionResponse;
import mx.london18.cctv.adapters.in.rest.response.VapidPublicKeyResponse;
import mx.london18.cctv.application.notification.commands.RegisterPushSubscriptionCommand;
import mx.london18.cctv.application.notification.config.WebPushSettings;
import mx.london18.cctv.application.notification.ports.in.PushSubscriptionUseCase;

/**
 * Browser-facing VAPID public key is safe to expose.
 * Registration and revocation are server-to-server operations: NEVER embed
 * X-Notification-Key in SPA source code.
 */
@RestController
@RequestMapping("/api/push")
public class PushSubscriptionController {

    private final PushSubscriptionUseCase useCase;
    private final WebPushSettings settings;
    private final String apiKey;

    public PushSubscriptionController(PushSubscriptionUseCase useCase,
            WebPushSettings settings,
            @Value("${NOTIFICATION_SENDER_API_KEY:}") String apiKey) {
        this.useCase = useCase;
        this.settings = settings;
        this.apiKey = apiKey;
    }

    @GetMapping("/vapid-public-key")
    public ResponseEntity<VapidPublicKeyResponse> publicKey() {
        if (!settings.configured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        return ResponseEntity.ok(new VapidPublicKeyResponse(settings.publicKey()));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<RegisterPushSubscriptionResponse> register(
            @RequestHeader(value = "X-Notification-Key", required = false) String providedKey,
            @Valid @RequestBody RegisterPushSubscriptionRequest request) {

        HttpStatus denied = authorizationFailure(providedKey);
        if (denied != null) {
            return ResponseEntity.status(denied).build();
        }
        if (!settings.configured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }

        String subscriberKey = useCase.register(new RegisterPushSubscriptionCommand(
                request.appId(), request.endpoint(), request.keys().p256dh(),
                request.keys().auth()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegisterPushSubscriptionResponse(subscriberKey));
    }

    @DeleteMapping("/subscriptions/{subscriberKey}")
    public ResponseEntity<Void> deactivate(
            @RequestHeader(value = "X-Notification-Key", required = false) String providedKey,
            @PathVariable String subscriberKey) {

        HttpStatus denied = authorizationFailure(providedKey);
        if (denied != null) {
            return ResponseEntity.status(denied).build();
        }
        useCase.deactivate(subscriberKey);
        return ResponseEntity.noContent().build();
    }

    private HttpStatus authorizationFailure(String providedKey) {
        if (apiKey == null || apiKey.isBlank()) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        if (providedKey == null || !MessageDigest.isEqual(
                apiKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8))) {
            return HttpStatus.UNAUTHORIZED;
        }
        return null;
    }
}

