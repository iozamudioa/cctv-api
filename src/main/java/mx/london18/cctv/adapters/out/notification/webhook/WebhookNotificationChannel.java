package mx.london18.cctv.adapters.out.notification.webhook;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.NotificationChannel;
import mx.london18.cctv.adapters.out.notification.util.ConfigurationConstants;
import mx.london18.cctv.adapters.out.notification.webhook.transformer.NotificationTransformer;
import mx.london18.cctv.application.notification.model.Notification;

@Component
@Slf4j
public class WebhookNotificationChannel implements NotificationChannel {

    private static final String CHANNEL_ID = "webhook";

    private final RestClient restClient;

    private final Map<String, NotificationTransformer> transformers;

    public WebhookNotificationChannel(RestClient restClient,
            List<NotificationTransformer> transformers) {
        this.restClient = restClient;
        this.transformers = transformers.stream().collect(
                Collectors.toUnmodifiableMap(NotificationTransformer::id, Function.identity()));
    }

    @Override
    public String id() {
        return CHANNEL_ID;
    }

    @Override
    public void publish(Notification notification, Map<String, Object> configuration) {

        log.info("Publishing '{}' through webhook", notification.type());

        String uri = (String) configuration.get(ConfigurationConstants.URI);

        String transformerId = (String) configuration.get(ConfigurationConstants.TRANSFORMER);

        if (uri == null) {
            throw new IllegalStateException("Missing webhook uri configuration");
        }

        Object payload = transform(notification, transformerId);

        try {
            restClient.post().uri(uri).body(payload).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.error("Error publishing notification '{}' through webhook", notification.type(), e);
        }

    }

    private Object transform(Notification notification, String transformerId) {

        NotificationTransformer transformer = transformers.get(transformerId);

        if (transformer == null) {
            throw new IllegalStateException("Unknown transformer '%s'".formatted(transformerId));
        }

        return transformer.transform(notification);
    }

}
