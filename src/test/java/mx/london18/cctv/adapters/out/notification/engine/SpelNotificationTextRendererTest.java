package mx.london18.cctv.adapters.out.notification.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SpelNotificationTextRendererTest {

    private final SpelNotificationTextRenderer renderer =
            new SpelNotificationTextRenderer(new SpelNotificationTemplateEngine());

    @Test
    void evaluatesSpelExpressionUsingMetadata() {
        String result = renderer.render(
                "'Hola ' + event.metadata['nombre'] + ', esta es la hora: ' + event.metadata['hora']",
                Map.of("nombre", "Olda", "hora", "08:45"));

        assertEquals("Hola Olda, esta es la hora: 08:45", result);
    }

    @Test
    void evaluatesLiteralTitleWithSpel() {
        String result = renderer.render("'Saludo de CCTV API'", Map.of());

        assertEquals("Saludo de CCTV API", result);
    }

    @Test
    void acceptsNullTitle() {
        assertNull(renderer.render(null, Map.of()));
    }
}
