package mx.london18.cctv.adapters.out.notification.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SpelNotificationTextRendererTest {

    private final SpelNotificationTextRenderer renderer =
            new SpelNotificationTextRenderer(new SpelNotificationTemplateEngine());

    @Test
    void resolvesSimplePlaceholdersFromMetadata() {
        String result = renderer.interpolate(
                "Hola <<nombre>> esta es la hora: <<hora>>",
                Map.of("nombre", "Olda", "hora", "08:45"));

        assertEquals("Hola Olda esta es la hora: 08:45", result);
    }

    @Test
    void supportsExistingSpelInterpolation() {
        String result = renderer.interpolate(
                "Hola {{event.metadata['nombre']}}",
                Map.of("nombre", "Olda"));

        assertEquals("Hola Olda", result);
    }

    @Test
    void failsForMissingSimpleMetadata() {
        assertThrows(IllegalArgumentException.class, () ->
                renderer.interpolate("Hola <<nombre>>", Map.of()));
    }

    @Test
    void leavesPlainMessageUntouched() {
        assertEquals("Hola mundo", renderer.interpolate("Hola mundo", Map.of()));
    }
}
