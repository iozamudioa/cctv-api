package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import mx.london18.cctv.domain.model.configuration.DeliveryTemplate;

public record SaveNotifierRequest(

        @NotBlank String notificationType,

        @NotNull Boolean enabled,

        String schedule,

        String integrationId,

        DeliveryTemplate deliveryTemplate

) {

}
