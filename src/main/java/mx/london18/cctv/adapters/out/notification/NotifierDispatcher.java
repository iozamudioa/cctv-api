package mx.london18.cctv.adapters.out.notification;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.aop.ApplyNotificationPolicies;
import mx.london18.cctv.adapters.out.notification.engine.SpelNotificationTemplateEngine;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.DeliverySender;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.model.configuration.DeliveryTemplate;
import mx.london18.cctv.domain.model.configuration.Integration;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotifierDispatcher {

    private final IntegrationRegistry integrationRegistry;
    private final SpelNotificationTemplateEngine templateEngine;
    private final DeliverySender deliverySender;

    @ApplyNotificationPolicies
    @SuppressWarnings("unchecked")
    public void dispatch(Notifier notifier, Notification notification) {

        String integrationId = notifier.integrationId();

        if (integrationId == null || integrationId.isBlank()) {
            log.warn("Notifier '{}' does not define an integration", notifier.id());
            return;
        }

        Integration integration = integrationRegistry.findById(integrationId);

        DeliveryTemplate deliveryTemplate = notifier.deliveryTemplate();

        Object payload = templateEngine.render(notification, deliveryTemplate.payload());

        Map<String, Object> resolvedConfiguration =
                integration.configuration() != null ? new HashMap<>(integration.configuration())
                        : new HashMap<>();

        if (deliveryTemplate.configuration() != null) {

            Map<String, Object> dynamicConfiguration = (Map<String, Object>) templateEngine
                    .render(notification, deliveryTemplate.configuration());

            resolvedConfiguration.putAll(dynamicConfiguration);
        }

        Delivery delivery = new Delivery(integration.id(), integration.channel(),
                Map.copyOf(resolvedConfiguration), payload);

        deliverySender.send(delivery);
    }
}
