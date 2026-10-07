package mx.london18.cctv.adapters.out.notification;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.model.Delivery;
import mx.london18.cctv.application.notification.ports.out.DeliverySender;

@Component
@Slf4j
public class DeliveryDispatcher implements DeliverySender {

    private final Executor executor;

    private final Map<String, ChannelAdapter> availableChannels;

    public DeliveryDispatcher(@Qualifier("notificationExecutor") Executor executor,
            List<ChannelAdapter> channels) {

        this.executor = executor;
        this.availableChannels = channels.stream()
                .collect(Collectors.toUnmodifiableMap(ChannelAdapter::type, Function.identity()));
    }

    @Override
    public void send(Delivery delivery) {

        ChannelAdapter channel = availableChannels.get(delivery.channel());

        if (channel == null) {
            log.warn("Channel '{}' for integration '{}' is not registered", delivery.channel(),
                    delivery.integrationId());
            return;
        }

        executor.execute(() -> {
            try {
                channel.send(delivery);
            } catch (Exception exception) {
                log.error("Error publishing delivery through integration '{}'",
                        delivery.integrationId(), exception);
            }
        });
    }
}
