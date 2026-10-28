package mx.london18.cctv.adapters.in.rest.request;

import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record SendNotificationRequest(
        @NotBlank String id,
        @NotBlank String source,
        String templateId,
        String title,
        String message,
        Map<String, Object> metadata,
        @NotEmpty List<@Valid NotificationTargetRequest> targets) {
}
