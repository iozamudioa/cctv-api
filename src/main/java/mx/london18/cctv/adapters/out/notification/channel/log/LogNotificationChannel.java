package mx.london18.cctv.adapters.out.notification.channel.log;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.ChannelAdapter;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.application.notification.model.Delivery;

@Component
@Slf4j
@RequiredArgsConstructor
public class LogNotificationChannel implements ChannelAdapter {

    @Override
    public String type() {
        return "log";
    }

    @Override
    public void publish(Delivery delivery) {

        Object configuredPayload =
                delivery.configuration().get(NotificationConfigurationKeys.PAYLOAD);

        if (configuredPayload == null) {
            log.info("Notification: {}", delivery.payload());
            return;
        }

        String message = delivery.payload().toString();

        log.info("{}", message);


    }

}
