package mx.london18.cctv.adapters.in.rest.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import mx.london18.cctv.adapters.in.rest.request.SendNotificationRequest;
import mx.london18.cctv.application.notification.commands.NotificationTarget;
import mx.london18.cctv.application.notification.commands.SendNotificationCommand;
import mx.london18.cctv.application.notification.ports.in.SendNotificationUseCase;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final SendNotificationUseCase sendNotificationUseCase;
    private final String senderApiKey;

    public NotificationController(SendNotificationUseCase sendNotificationUseCase,
            @Value("${NOTIFICATION_SENDER_API_KEY:}") String senderApiKey) {
        this.sendNotificationUseCase = sendNotificationUseCase;
        this.senderApiKey = senderApiKey;
    }

    @PostMapping("/send")
    public ResponseEntity<Void> send(
            @RequestHeader(value = "X-Notification-Key", required = false) String providedKey,
            @Valid @RequestBody SendNotificationRequest request) {

        // A missing server-side key disables the endpoint (fail closed).
        if (senderApiKey == null || senderApiKey.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        if (providedKey == null || !MessageDigest.isEqual(
                senderApiKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var targets = request.targets().stream()
                .map(target -> new NotificationTarget(
                        target.integrationId(), target.recipient()))
                .toList();

        sendNotificationUseCase.send(new SendNotificationCommand(
                request.id(), request.source(), request.templateId(), request.title(), request.message(),
                request.metadata(), targets));

        return ResponseEntity.accepted().build();
    }
}
