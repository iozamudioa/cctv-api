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
import mx.london18.cctv.adapters.out.notification.aop.ApplyNotificationPolicies;
import mx.london18.cctv.adapters.out.notification.engine.SpelNotificationTemplateEngine;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.properties.services.IntegrationRegistry;
import mx.london18.cctv.domain.model.configuration.Integration;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
@Slf4j
public class NotifierDispatcher {

    private final Executor executor;

    private final Map<String, ChannelAdapter> availableChannels;

    private final IntegrationRegistry integrationRegistry;

    private final SpelNotificationTemplateEngine templateEngine;

    public NotifierDispatcher(IntegrationRegistry integrationRegistry,
            @Qualifier("notificationExecutor") Executor executor, List<ChannelAdapter> channels,
            SpelNotificationTemplateEngine templateEngine) {

        this.integrationRegistry = integrationRegistry;
        this.executor = executor;

        this.availableChannels = channels.stream()
                .collect(Collectors.toUnmodifiableMap(ChannelAdapter::type, Function.identity()));

        this.templateEngine = templateEngine;
    }

    @ApplyNotificationPolicies
    @SuppressWarnings("unchecked")
    public void dispatch(Notifier notifier, Notification notification) {

        String integrationId = notifier.integrationId();

        if (integrationId == null || integrationId.isBlank()) {

            log.warn("Notifier '{}' does not define an integration", notifier.id());

            return;
        }

        Integration integration = integrationRegistry.findById(integrationId);

        String channelType = integration.channel();

        ChannelAdapter channel = availableChannels.get(channelType);

        if (channel == null) {

            log.warn("Notification channel type '{}' for notifier '{}' is not registered",
                    channelType, notifier.id());

            return;
        }

        Object payload = templateEngine.render(notification, notifier.deliveryTemplate().payload());

        Map<String, Object> resolvedConfiguration = new HashMap<>(integration.configuration());

        if (notifier.deliveryTemplate().configuration() != null) {

            Map<String, Object> dynamicConfiguration = (Map<String, Object>) templateEngine
                    .render(notification, notifier.deliveryTemplate().configuration());

            resolvedConfiguration.putAll(dynamicConfiguration);
        }

        Delivery delivery = new Delivery(notifier.id(), integration.id(), integration.channel(),
                Map.copyOf(resolvedConfiguration), payload);

        executor.execute(() -> publishToChannel(channel, delivery));
    }

    private void publishToChannel(ChannelAdapter channel, Delivery delivery) {

        try {

            channel.publish(delivery);

        } catch (Exception exception) {

            log.error("Error publishing notification through notifier '{}' " + "and channel '{}'",
                    delivery.notifierId(), delivery.channel(), exception);
        }
    }
}
