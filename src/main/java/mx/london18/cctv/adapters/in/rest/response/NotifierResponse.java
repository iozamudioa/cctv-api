package mx.london18.cctv.adapters.in.rest.response;

import mx.london18.cctv.domain.model.configuration.DeliveryTemplate;

public record NotifierResponse(String id, String notificationType, Boolean enabled, String schedule,
                String integrationId, DeliveryTemplate deliveryTemplate) {

}
