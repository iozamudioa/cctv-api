package mx.london18.cctv.adapters.out.notification.channel.email;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.application.notification.commands.SendMailCommand;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.ports.in.SendMailUseCase;

/**
 * Resolves the existing Delivery contract for both direct Sender and event Notifiers.
 * Only integration configuration may define the sender identity.
 */
@Component
@RequiredArgsConstructor
public class EmailNotificationChannel implements ChannelAdapter {

    private static final String CHANNEL_ID = "email";

    private final SendMailUseCase sendMailUseCase;

    @Override
    public String type() {
        return CHANNEL_ID;
    }

    @Override
    public void send(Delivery delivery) {
        Map<String, Object> configuration = delivery.configuration();
        Map<?, ?> payload = delivery.payload() instanceof Map<?, ?> map ? map : Map.of();
        Map<String, Object> options = delivery.options();
        // Direct Sender resolves To via destination. The configuration fallback
        // remains available for the existing event-based Notifiers.
        Map<?, ?> configuredRecipient = configuration.get("recipient") instanceof Map<?, ?> map
                ? map : Map.of();

        Object to = first(delivery.destination(),
                configuredRecipient.get("email"), configuredRecipient.get("to"),
                payload.get("to"), configuration.get("to"));
        Object cc = first(options.get("cc"), configuredRecipient.get("cc"),
                payload.get("cc"), configuration.get("cc"));
        Object bcc = first(options.get("bcc"), configuredRecipient.get("bcc"),
                payload.get("bcc"), configuration.get("bcc"));

        String subject = firstText(payload.get("subject"), payload.get("title"),
                configuration.get("subject"), "Notificación");
        String body = delivery.payload() instanceof String text ? text
                : firstText(payload.get("message"), payload.get("body"));
        Object html = first(options.get("html"), payload.get("html"), configuration.get("html"));

        sendMailUseCase.send(new SendMailCommand(
                delivery.integrationId(),
                text(configuration.get("from")),
                text(configuration.get("fromName")),
                text(configuration.get("replyTo")),
                addresses(to),
                addresses(cc),
                addresses(bcc),
                subject,
                body,
                Boolean.TRUE.equals(html) || "true".equalsIgnoreCase(text(html)),
                configuration));
    }

    private Object first(Object... values) {
        for (Object value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private String firstText(Object... values) {
        for (Object value : values) {
            String candidate = text(value);
            if (candidate != null && !candidate.isBlank()) {
                return candidate;
            }
        }
        return null;
    }

    private String text(Object value) {
        return value instanceof String string ? string : null;
    }

    private List<String> addresses(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof String string) {
            return splitAddresses(string);
        }
        if (value instanceof List<?> list) {
            return list.stream()
                    .flatMap(item -> {
                        if (!(item instanceof String string)) {
                            throw new IllegalArgumentException("Email address must be a string");
                        }
                        return splitAddresses(string).stream();
                    })
                    .toList();
        }
        throw new IllegalArgumentException("Email recipients must be a string or a list");
    }

    private List<String> splitAddresses(String value) {
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(address -> !address.isEmpty())
                .toList();
    }
}
