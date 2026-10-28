package mx.london18.cctv.application.notification.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import mx.london18.cctv.application.notification.commands.*;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.ports.out.DeliverySender;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.model.configuration.Integration;

class SendNotificationServiceTest {
    private final IntegrationRegistry registry = mock(IntegrationRegistry.class);
    private final DeliverySender sender = mock(DeliverySender.class);
    private final SendNotificationService service = new SendNotificationService(registry, sender);

    @Test
    void resolvesIntegrationAndDispatches() {
        when(registry.findById("ws")).thenReturn(new Integration("ws", "websocket",
                Map.of("topic", "/topic/default")));
        service.send(new SendNotificationCommand("id-1", "homelab", "Alert", "Restarted",
                Map.of("severity", "INFO"),
                List.of(new NotificationTarget("ws", Map.of("topic", "/topic/default")))));
        ArgumentCaptor<Delivery> capture = ArgumentCaptor.forClass(Delivery.class);
        verify(sender).send(capture.capture());
        assertEquals("websocket", capture.getValue().channel());
        assertEquals("Restarted", ((Map<?, ?>) capture.getValue().payload()).get("message"));
    }

    @Test
    void unknownIntegrationPreventsPartialDispatch() {
        when(registry.findById("ws")).thenReturn(new Integration("ws", "websocket", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> service.send(
                new SendNotificationCommand("id-1", "homelab", null, "Message", Map.of(),
                List.of(new NotificationTarget("ws", Map.of()),
                        new NotificationTarget("missing", Map.of())))));
        verify(sender, never()).send(any());
    }
}
