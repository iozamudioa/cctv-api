package mx.london18.cctv.adapters.out.notification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;
import mx.london18.cctv.application.properties.services.ChannelNotifierRegistry;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

@Component
@Slf4j
public class NotificationDispatcher implements NotificationPublisher {

    private static final String TYPE = "type";
    private static final String ENABLED = "enabled";
    private static final String SCHEDULE = "schedule";
    private static final String PAYLOAD = "payload";

    private final Executor executor;
    private final Map<String, ChannelAdapter> availableChannels;
    private final ChannelNotifierRegistry notifierRegistry;

    public NotificationDispatcher(ChannelNotifierRegistry notifierRegistry,
            @Qualifier("notificationExecutor") Executor executor, List<ChannelAdapter> channels) {

        this.notifierRegistry = notifierRegistry;
        this.executor = executor;
        this.availableChannels = channels.stream()
                .collect(Collectors.toUnmodifiableMap(ChannelAdapter::type, Function.identity()));
    }

    @Override
    public void publish(Notification notification) {

        List<ChannelNotifier> notifiers =
                notifierRegistry.findByNotificationType(notification.type());

        if (notifiers.isEmpty()) {
            log.debug("No notifiers configured for notification '{}'", notification.type());
            return;
        }

        notifiers.forEach(notifier -> dispatch(notifier, notification));
    }

    private void dispatch(ChannelNotifier notifier, Notification notification) {

        String channelType = notifier.channel();

        if (channelType == null || channelType.isBlank()) {
            log.warn("Notifier '{}' does not define a channel type", notifier.id());
            return;
        }

        ChannelAdapter channel = availableChannels.get(channelType);

        if (channel == null) {
            log.warn("Notification channel type '{}' for notifier '{}' is not registered",
                    channelType, notifier.id());
            return;
        }

        Map<String, Object> configuration = buildConfiguration(notifier);

        executor.execute(
                () -> publishToChannel(notifier.id(), channel, notification, configuration));
    }

    private Map<String, Object> buildConfiguration(ChannelNotifier notifier) {

        Map<String, Object> configuration = new HashMap<>();

        if (notifier.configuration() != null) {
            configuration.putAll(notifier.configuration());
        }

        configuration.put(TYPE, notifier.channel());
        configuration.put(ENABLED, notifier.enabled());

        if (notifier.schedule() != null && !notifier.schedule().isBlank()) {

            configuration.put(SCHEDULE, notifier.schedule());
        }

        if (notifier.payload() != null) {
            configuration.put(PAYLOAD, notifier.payload());
        }

        return Map.copyOf(configuration);
    }

    private void publishToChannel(String channelName, ChannelAdapter channel,
            Notification notification, Map<String, Object> configuration) {

        try {

            channel.publish(channelName, notification, configuration);

        } catch (Exception exception) {

            log.error("Error publishing notification '{}' through notifier '{}'",
                    notification.type(), channelName, exception);
        }
    }

}
