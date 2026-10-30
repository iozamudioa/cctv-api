package mx.london18.cctv.adapters.in.rest.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import mx.london18.cctv.adapters.in.rest.request.RegisterPushSubscriptionRequest;
import mx.london18.cctv.adapters.in.rest.request.PushTestNotificationRequest;
import mx.london18.cctv.adapters.in.rest.response.RegisterPushSubscriptionResponse;
import mx.london18.cctv.adapters.in.rest.response.VapidPublicKeyResponse;
import mx.london18.cctv.adapters.in.rest.response.PushSubscriptionSummaryResponse;
import mx.london18.cctv.application.notification.commands.RegisterPushSubscriptionCommand;
import mx.london18.cctv.application.notification.commands.FindPushSubscriptionsQuery;
import mx.london18.cctv.application.notification.config.WebPushSettings;
import mx.london18.cctv.application.notification.ports.in.PushSubscriptionUseCase;
import mx.london18.cctv.application.notification.services.PushTestNotificationService;

/**
 * Browser-facing VAPID public key is safe to expose.
 * Registration and revocation are server-to-server operations: NEVER embed
 * X-Notification-Key in SPA source code.
 */
@RestController
@RequestMapping("/api/push")
public class PushSubscriptionController {

    private final PushSubscriptionUseCase useCase;
    private final PushTestNotificationService testService;
    private final WebPushSettings settings;
    private final String apiKey;
    private final boolean testEnabled;
    private final String testOrigin;

    public PushSubscriptionController(PushSubscriptionUseCase useCase,
            PushTestNotificationService testService,
            WebPushSettings settings,
            @Value("${NOTIFICATION_SENDER_API_KEY:}") String apiKey,
            @Value("${RAVEN_PUSH_TEST_ENABLED:false}") boolean testEnabled,
            @Value("${RAVEN_PUSH_TEST_ORIGIN:https://cctv-api.ioza.dev}") String testOrigin) {
        this.useCase = useCase;
        this.testService = testService;
        this.settings = settings;
        this.apiKey = apiKey;
        this.testEnabled = testEnabled;
        this.testOrigin = testOrigin;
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
                request.keys().auth(), request.device(), request.client(),
                request.externalUserId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegisterPushSubscriptionResponse(subscriberKey));
    }

    /**
     * Protected administrative lookup. A required appId scopes each search and
     * the returned projection never contains push endpoint or encryption keys.
     */
    @GetMapping("/subscriptions")
    public ResponseEntity<List<PushSubscriptionSummaryResponse>> findSubscriptions(
            @RequestHeader(value = "X-Notification-Key", required = false) String providedKey,
            @RequestParam String appId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String externalUserId,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        HttpStatus denied = authorizationFailure(providedKey);
        if (denied != null) {
            return ResponseEntity.status(denied).build();
        }
        var results = useCase.findAll(new FindPushSubscriptionsQuery(
                appId, deviceId, externalUserId, origin, active, page, size));
        return ResponseEntity.ok(results.stream()
                .map(PushSubscriptionSummaryResponse::from).toList());
    }

    @GetMapping("/subscriptions/{subscriberKey}")
    public ResponseEntity<PushSubscriptionSummaryResponse> findSubscription(
            @RequestHeader(value = "X-Notification-Key", required = false) String providedKey,
            @PathVariable String subscriberKey) {
        HttpStatus denied = authorizationFailure(providedKey);
        if (denied != null) {
            return ResponseEntity.status(denied).build();
        }
        return useCase.findById(subscriberKey)
                .map(PushSubscriptionSummaryResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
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

    /**
     * Demo-only: does not accept arbitrary recipients or messages. Browser must
     * prove possession of its own registered subscription; Origin must match
     * the page served by this Raven deployment.
     */
    @PostMapping("/test")
    public ResponseEntity<Void> testNotification(
            @RequestHeader(value = "Origin", required = false) String origin,
            @Valid @RequestBody PushTestNotificationRequest request) {
        if (!testEnabled) {
            return ResponseEntity.notFound().build();
        }
        if (!testOrigin.equals(origin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!settings.configured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }

        boolean accepted = testService.test(
                request.integrationId(), request.subscriberKey(),
                request.endpoint(), request.keys().p256dh(), request.keys().auth());
        return accepted
                ? ResponseEntity.accepted().build()
                : ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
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

