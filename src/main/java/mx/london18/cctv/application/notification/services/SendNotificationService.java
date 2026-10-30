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
import mx.london18.cctv.application.notification.ports.out.NotificationTemplateRepositoryPort;
import mx.london18.cctv.application.notification.ports.out.NotificationTextRenderer;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.exception.NotificationTemplateNotFoundException;
import mx.london18.cctv.domain.model.configuration.Integration;
import mx.london18.cctv.domain.model.configuration.NotificationTemplate;

@Service
@RequiredArgsConstructor
public class SendNotificationService implements SendNotificationUseCase {

    private final IntegrationRegistry integrationRegistry;
    private final DeliverySender deliverySender;
    private final NotificationTemplateRepositoryPort templateRepository;
    private final NotificationTextRenderer textRenderer;

    @Override
    public void send(SendNotificationCommand command) {
        Map<String, Object> payload = buildPayload(command);

        // Resolve every target before enqueuing any delivery.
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
            if (("email".equals(integration.channel())
                    || "webpush".equals(integration.channel()))
                    && (target.destination() == null || target.destination().isBlank())) {
                throw new IllegalArgumentException(
                        "destination is required for integration: " + integration.id());
            }
            if ("webpush".equals(integration.channel())) {
                Object appId = configuration.get("appId");
                if (!(appId instanceof String value) || value.isBlank()) {
                    throw new IllegalArgumentException(
                            "Missing appId for Web Push integration: " + integration.id());
                }
                if (!target.destination().matches("sub_[A-Za-z0-9_-]{43}")) {
                    throw new IllegalArgumentException("Invalid Web Push subscriberKey");
                }
            }

            deliveries.add(new Delivery(integration.id(), integration.channel(),
                    Collections.unmodifiableMap(configuration), payload,
                    target.destination(), target.options()));
        }
        deliveries.forEach(deliverySender::send);
    }

    private Map<String, Object> buildPayload(SendNotificationCommand command) {
        Map<String, Object> metadata = command.metadata() == null
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(command.metadata()));

        String title = command.title();
        String message = command.message();

        if (command.templateId() != null && !command.templateId().isBlank()) {
            NotificationTemplate template = templateRepository.findById(command.templateId())
                    .orElseThrow(() -> new NotificationTemplateNotFoundException(
                            command.templateId()));
            title = textRenderer.render(template.title(), metadata);
            message = textRenderer.render(template.message(), metadata);
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "message is required when no template supplies one");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", command.id());
        payload.put("source", command.source());
        if (title != null && !title.isBlank()) {
            payload.put("title", title);
        }
        payload.put("message", message);
        payload.put("metadata", metadata);
        return Collections.unmodifiableMap(payload);
    }
}
