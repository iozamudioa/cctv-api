package mx.london18.cctv.adapters.out.notification.policy;

import java.util.Map;
import mx.london18.cctv.application.notification.model.Notification;

public interface ChannelPolicy {

    boolean supports(Map<String, Object> configuration);

    boolean allow(String channelName, Notification notification, Map<String, Object> configuration);

}
