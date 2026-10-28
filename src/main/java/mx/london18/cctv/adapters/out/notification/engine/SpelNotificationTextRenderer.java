package mx.london18.cctv.adapters.out.notification.engine;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.model.TemplateNotificationEvent;
import mx.london18.cctv.application.notification.ports.out.NotificationTextRenderer;

@Component
@RequiredArgsConstructor
public class SpelNotificationTextRenderer implements NotificationTextRenderer {

    private static final Pattern SIMPLE_PLACEHOLDER =
            Pattern.compile("<<([a-zA-Z_][a-zA-Z0-9_]*)>>");

    private final SpelNotificationTemplateEngine templateEngine;

    @Override
    public String interpolate(String template, Map<String, Object> metadata) {
        if (template == null) {
            return null;
        }

        Matcher matcher = SIMPLE_PLACEHOLDER.matcher(template);
        StringBuilder normalized = new StringBuilder();

        while (matcher.find()) {
            String key = matcher.group(1);
            if (!metadata.containsKey(key)) {
                throw new IllegalArgumentException("Missing template metadata: " + key);
            }
            matcher.appendReplacement(normalized,
                    Matcher.quoteReplacement("{{event.metadata['" + key + "']}}"));
        }
        matcher.appendTail(normalized);

        Notification notification = new Notification(new TemplateNotificationEvent(metadata));
        return (String) templateEngine.interpolate(notification, normalized.toString());
    }
}
