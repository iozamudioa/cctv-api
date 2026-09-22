package mx.london18.cctv.adapters.in.rest.request;

import java.util.Map;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SaveChannelNotifierRequest(

        @NotBlank String notificationType,

        @NotBlank String channel,

        @NotNull Boolean enabled,

        String schedule,

        Map<String, Object> configuration,

        Map<String, String> payload

) {

}
