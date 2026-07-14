package mx.london18.cctv.adapters.out.notification;

import java.util.Map;
import mx.london18.cctv.application.notification.model.Notification;

public interface ChannelAdapter {

    String type();

    void publish(String channelName, Notification notification, Map<String, Object> configuration);

}
