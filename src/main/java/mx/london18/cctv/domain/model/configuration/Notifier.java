package mx.london18.cctv.domain.model.configuration;

public record Notifier(String id, String notificationType, boolean enabled, String schedule,

        String integrationId

        , DeliveryTemplate deliveryTemplate) {

}
