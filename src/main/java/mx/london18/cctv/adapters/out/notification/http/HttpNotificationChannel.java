package mx.london18.cctv.adapters.out.notification.http;

import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.adapters.out.notification.engine.SpelNotificationTemplateEngine;
import mx.london18.cctv.application.notification.model.Notification;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class HttpNotificationChannel implements ChannelAdapter {

    private static final String CHANNEL_ID = "http";

    private final RestClient restClient;
    private final SpelNotificationTemplateEngine engine;
    private final ObjectMapper objectMapper;

    @Override
    public String type() {
        return CHANNEL_ID;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void publish(String channelName, Notification notification,
            Map<String, Object> configuration) {

        log.info("Publishing '{} - {} -> {}' through http", notification.id().toString(),
                notification.type(), channelName);

        String uri = (String) configuration.get(NotificationConfigurationKeys.URI);

        if (uri == null) {
            throw new IllegalStateException("Missing http uri configuration");
        }

        if (uri.isEmpty()) {
            throw new IllegalStateException("Http uri configuration is empty");
        }

        Object queryConfig = configuration.get(NotificationConfigurationKeys.QUERY);

        if (queryConfig != null) {
            Map<String, Object> query =
                    (Map<String, Object>) engine.render(notification, queryConfig);

            uri = buildUri(uri, query).toString();
        }

        String method = (String) configuration.get(NotificationConfigurationKeys.METHOD);

        if (method == null) {
            method = "POST";
            log.warn("method not found in configuration, apply default: {}", method);
        }

        ResponseEntity<Void> response;
        HttpMethod httpMethod = HttpMethod.valueOf(method);

        switch (method) {
            case "GET", "DELETE" -> {
                log.info("{}: {}", method, uri);
                response = restClient.method(httpMethod).uri(uri).retrieve().toBodilessEntity();
            }
            case "POST", "PUT", "PATCH" -> {
                Object payload = engine.render(notification,
                        configuration.get(NotificationConfigurationKeys.PAYLOAD));
                log.info("{}: {} -X {}", method, uri, objectMapper.writeValueAsString(payload));
                response = restClient.method(httpMethod).uri(uri).body(payload).retrieve()
                        .toBodilessEntity();
            }

            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }

        log.info("Http response: {}", response);

    }

    private URI buildUri(String uri, Map<String, Object> query) {

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(uri);
        if (query != null) {
            query.forEach(builder::queryParam);
        }
        return builder.encode().build().toUri();

    }


}
