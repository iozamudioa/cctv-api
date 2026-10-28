package mx.london18.cctv.adapters.out.notification.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;
import org.junit.jupiter.api.Test;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.model.TemplateNotificationEvent;

class SpelNotificationTemplateEngineTest {

    private final SpelNotificationTemplateEngine engine =
            new SpelNotificationTemplateEngine();

    private final Notification notification = new Notification(
            new TemplateNotificationEvent(Map.of("nombre", "Olda")));

    @Test
    void evaluatesMapPropertyNotation() {
        assertEquals("Olda", engine.evaluate(
                notification, "event.metadata.nombre", String.class));
    }

    @Test
    void rendersStructuredPayloadUsingMapProperties() {
        Object rendered = engine.render(notification,
                Map.of("message", "'Hola ' + event.metadata.nombre"));
        assertEquals("Hola Olda", ((Map<?, ?>) rendered).get("message"));
    }

    @Test
    void interpolatesMapPropertiesWithoutChangingExistingBehavior() {
        assertEquals("Hola Olda", engine.interpolate(
                notification, "Hola {{event.metadata.nombre}}"));
    }

    @Test
    void stillSupportsBracketNotation() {
        assertEquals("Olda", engine.evaluate(
                notification, "event.metadata['nombre']", String.class));
    }
}
