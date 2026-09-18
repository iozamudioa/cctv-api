package mx.london18.cctv.adapters.out.notification.policy;

import java.util.Map;
import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.application.notification.model.Notification;

@Component
public class EnabledChannelPolicy implements ChannelPolicy {

    @Override
    public boolean supports(Map<String, Object> configuration) {
        return true;
    }

    @Override
    public boolean allow(String channelName, Notification notification,
            Map<String, Object> configuration) {

        return !Boolean.FALSE.equals(configuration.get(NotificationConfigurationKeys.ENABLED));
    }
}
