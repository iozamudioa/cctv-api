package mx.london18.cctv.adapters.out.notification.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SpelNotificationTextRendererTest {

    private final SpelNotificationTextRenderer renderer =
            new SpelNotificationTextRenderer(new SpelNotificationTemplateEngine());

    @Test
    void evaluatesSpelUsingMetadataPropertyNotation() {
        String result = renderer.render(
                "'Hola ' + event.metadata.nombre + ', esta es la hora: ' + event.metadata.hora",
                Map.of("nombre", "Olda", "hora", "08:45"));

        assertEquals("Hola Olda, esta es la hora: 08:45", result);
    }

    @Test
    void keepsBracketNotationCompatible() {
        String result = renderer.render(
                "'Hola ' + event.metadata['nombre']",
                Map.of("nombre", "Olda"));

        assertEquals("Hola Olda", result);
    }

    @Test
    void supportsNestedMetadataPropertyNotation() {
        String result = renderer.render(
                "'Vehículo: ' + event.metadata.vehiculo.referencia",
                Map.of("vehiculo", Map.of("referencia", "ECO-123")));

        assertEquals("Vehículo: ECO-123", result);
    }

    @Test
    void evaluatesLiteralTitleWithSpel() {
        assertEquals("Saludo de CCTV API",
                renderer.render("'Saludo de CCTV API'", Map.of()));
    }

    @Test
    void acceptsNullTitle() {
        assertNull(renderer.render(null, Map.of()));
    }
}
