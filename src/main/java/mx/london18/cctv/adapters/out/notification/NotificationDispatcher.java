package mx.london18.cctv.adapters.out.notification;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.config.NotificationProperties;
import mx.london18.cctv.adapters.out.notification.util.ConfigurationConstants;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationDispatcher implements NotificationPublisher {

    private final NotificationProperties properties;

    /**
     * id() -> NotificationChannel
     */
    private final List<NotificationChannel> channels;

    @Override
    public void publish(Notification notification) {

        Map<String, Map<String, Object>> configuredChannels =
                properties.getChannels(notification.type());

        if (configuredChannels.isEmpty()) {
            log.debug("No channels configured for notification '{}'", notification.type());
            return;
        }

        Map<String, NotificationChannel> availableChannels = channels.stream()
                .collect(Collectors.toMap(NotificationChannel::id, Function.identity()));

        configuredChannels.entrySet().stream().filter(entry -> isEnabled(entry.getValue()))
                .forEach(entry -> {

                    String channelId = entry.getKey();
                    Map<String, Object> configuration = entry.getValue();

                    NotificationChannel channel = availableChannels.get(channelId);

                    if (channel == null) {
                        log.warn("Notification channel '{}' is not registered", channelId);
                        return;
                    }

                    publish(channel, notification, configuration);
                });

    }

    private boolean isEnabled(Map<String, Object> configuration) {
        return Boolean.TRUE.equals(configuration.get(ConfigurationConstants.ENABLED));
    }

    private void publish(NotificationChannel channel, Notification notification,
            Map<String, Object> configuration) {

        try {

            channel.publish(notification, configuration);

        } catch (Exception exception) {

            log.error("Error publishing notification '{}' through channel '{}'",
                    notification.type(), channel.id(), exception);

        }

    }
}
