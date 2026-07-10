package mx.london18.cctv.adapters.out.notification;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.config.NotificationProperties;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;

@Component
@Slf4j
public class NotificationDispatcher implements NotificationPublisher {

    private final NotificationProperties properties;
    private final Executor executor;
    private final Map<String, ChannelAdapter> availableChannels;

    public NotificationDispatcher(NotificationProperties properties,
            @Qualifier("notificationExecutor") Executor executor, List<ChannelAdapter> channels) {
        this.properties = properties;
        this.executor = executor;
        this.availableChannels = channels.stream()
                .collect(Collectors.toUnmodifiableMap(ChannelAdapter::id, Function.identity()));
    }

    @Override
    public void publish(Notification notification) {

        Map<String, Map<String, Object>> configuredChannels =
                properties.getChannels(notification.type());

        if (configuredChannels.isEmpty()) {
            log.debug("No channels configured for notification '{}'", notification.type());
            return;
        }

        configuredChannels.entrySet().stream().filter(entry -> isEnabled(entry.getValue()))
                .forEach(entry -> dispatch(entry, notification));
    }

    private void dispatch(Map.Entry<String, Map<String, Object>> entry, Notification notification) {

        String channelId = entry.getKey();
        Map<String, Object> channelConfiguration = entry.getValue();

        ChannelAdapter channel = availableChannels.get(channelId);

        if (channel == null) {
            log.warn("Notification channel '{}' is not registered", channelId);
            return;
        }

        executor.execute(() -> publishToChannel(channel, notification, channelConfiguration));
    }

    private boolean isEnabled(Map<String, Object> configuration) {
        return Boolean.TRUE.equals(configuration.get(NotificationConfigurationKeys.ENABLED));
    }

    private void publishToChannel(ChannelAdapter channel, Notification notification,
            Map<String, Object> channelConfiguration) {

        try {
            channel.publish(notification, channelConfiguration);
        } catch (Exception exception) {
            log.error("Error publishing notification '{}' through channel '{}'",
                    notification.type(), channel.id(), exception);
        }
    }
}
