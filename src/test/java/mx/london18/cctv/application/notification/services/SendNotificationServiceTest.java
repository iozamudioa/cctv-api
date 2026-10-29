package mx.london18.cctv.application.notification.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import mx.london18.cctv.application.notification.commands.*;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.ports.out.DeliverySender;
import mx.london18.cctv.application.notification.ports.out.NotificationTemplateRepositoryPort;
import mx.london18.cctv.application.notification.ports.out.NotificationTextRenderer;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.exception.NotificationTemplateNotFoundException;
import mx.london18.cctv.domain.model.configuration.Integration;
import mx.london18.cctv.domain.model.configuration.NotificationTemplate;

class SendNotificationServiceTest {

    private final IntegrationRegistry registry = mock(IntegrationRegistry.class);
    private final DeliverySender sender = mock(DeliverySender.class);
    private final NotificationTemplateRepositoryPort templates =
            mock(NotificationTemplateRepositoryPort.class);
    private final NotificationTextRenderer renderer = mock(NotificationTextRenderer.class);
    private final SendNotificationService service =
            new SendNotificationService(registry, sender, templates, renderer);

    @Test
    void plainMessageDoesNotResolveTemplates() {
        when(registry.findById("ws")).thenReturn(new Integration("ws", "websocket",
                Map.of("topic", "/topic/default")));
        service.send(new SendNotificationCommand("id-1", "homelab", null,
                "Alert", "Restarted", Map.of("severity", "INFO"),
                List.of(new NotificationTarget("ws", "/topic/default", Map.of()))));
        ArgumentCaptor<Delivery> capture = ArgumentCaptor.forClass(Delivery.class);
        verify(sender).send(capture.capture());
        assertEquals("websocket", capture.getValue().channel());
        assertEquals("Restarted", ((Map<?, ?>) capture.getValue().payload()).get("message"));
        verifyNoInteractions(templates, renderer);
    }

    @Test
    void templateEvaluatesSpelWithMetadataBeforeDispatch() {
        String expression =
                "'Hola ' + event.metadata['nombre'] + ', esta es la hora: ' + event.metadata['hora']";
        Map<String, Object> metadata = Map.of("nombre", "Olda", "hora", "08:45");
        when(templates.findById("greeting")).thenReturn(Optional.of(
                new NotificationTemplate("greeting", null, expression)));
        when(renderer.render(expression, metadata))
                .thenReturn("Hola Olda, esta es la hora: 08:45");
        when(registry.findById("telegram")).thenReturn(
                new Integration("telegram", "http", Map.of("uri", "http://example.invalid")));

        service.send(new SendNotificationCommand("id-2", "homelab", "greeting",
                null, null, metadata,
                List.of(new NotificationTarget("telegram", null, Map.of()))));

        ArgumentCaptor<Delivery> capture = ArgumentCaptor.forClass(Delivery.class);
        verify(sender).send(capture.capture());
        verify(renderer).render(expression, metadata);
        assertEquals("Hola Olda, esta es la hora: 08:45",
                ((Map<?, ?>) capture.getValue().payload()).get("message"));
    }

    @Test
    void missingTemplateDoesNotDispatch() {
        when(templates.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NotificationTemplateNotFoundException.class, () ->
                service.send(new SendNotificationCommand("id", "test", "missing",
                        null, null, Map.of(), List.of(
                                new NotificationTarget("telegram", null, Map.of())))));
        verify(sender, never()).send(any());
    }

    @Test
    void unknownIntegrationPreventsPartialDispatch() {
        when(registry.findById("ws")).thenReturn(new Integration("ws", "websocket", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> service.send(
                new SendNotificationCommand("id-1", "homelab", null, null,
                        "Message", Map.of(),
                        List.of(new NotificationTarget("ws", null, Map.of()),
                                new NotificationTarget("missing", null, Map.of())))));
        verify(sender, never()).send(any());
    }

    @Test
    void plainMessageRequiresMessage() {
        assertThrows(IllegalArgumentException.class, () ->
                service.send(new SendNotificationCommand("id", "test", null,
                        null, null, Map.of(), List.of(
                                new NotificationTarget("telegram", null, Map.of())))));
        verify(sender, never()).send(any());
    }
}
