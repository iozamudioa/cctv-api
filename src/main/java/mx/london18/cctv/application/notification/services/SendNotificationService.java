package mx.london18.cctv.application.notification.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.commands.NotificationTarget;
import mx.london18.cctv.application.notification.commands.SendNotificationCommand;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.ports.in.SendNotificationUseCase;
import mx.london18.cctv.application.notification.ports.out.DeliverySender;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.model.configuration.Integration;

@Service
@RequiredArgsConstructor
public class SendNotificationService implements SendNotificationUseCase {

    private final IntegrationRegistry integrationRegistry;
    private final DeliverySender deliverySender;

    @Override
    public void send(SendNotificationCommand command) {
        Map<String, Object> payload = buildPayload(command);

        // Prepare every delivery before submitting any to the executor.
        List<Delivery> deliveries = new ArrayList<>();
        for (NotificationTarget target : command.targets()) {
            Integration integration = integrationRegistry.findById(target.integrationId());
            if (integration == null) {
                throw new IllegalArgumentException(
                        "Unknown integrationId: " + target.integrationId());
            }
            if (integration.channel() == null || integration.channel().isBlank()) {
                throw new IllegalArgumentException(
                        "Integration has no channel: " + integration.id());
            }

            Map<String, Object> configuration = new LinkedHashMap<>();
            if (integration.configuration() != null) {
                configuration.putAll(integration.configuration());
            }
            if (target.recipient() != null && !target.recipient().isEmpty()) {
                configuration.put("recipient", Collections.unmodifiableMap(
                        new LinkedHashMap<>(target.recipient())));
            }

            deliveries.add(new Delivery(integration.id(), integration.channel(),
                    Collections.unmodifiableMap(configuration), payload));
        }
        deliveries.forEach(deliverySender::send);
    }

    private Map<String, Object> buildPayload(SendNotificationCommand command) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", command.id());
        payload.put("source", command.source());
        if (command.title() != null && !command.title().isBlank()) {
            payload.put("title", command.title());
        }
        payload.put("message", command.message());
        payload.put("metadata", command.metadata() == null ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(command.metadata())));
        return Collections.unmodifiableMap(payload);
    }
}
