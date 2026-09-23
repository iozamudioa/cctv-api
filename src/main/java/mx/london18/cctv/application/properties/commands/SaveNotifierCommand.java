package mx.london18.cctv.application.properties.commands;

import mx.london18.cctv.domain.model.configuration.DeliveryTemplate;

public record SaveNotifierCommand(String id, String notificationType, Boolean enabled,
        String schedule, String integrationId, DeliveryTemplate deliveryTemplate) {

}
