package mx.london18.cctv.adapters.in.rest.request;

import java.util.Map;
import jakarta.validation.constraints.NotBlank;

public record NotificationTargetRequest(
        @NotBlank String integrationId,
        String destination,
        Map<String, Object> options) {
}
