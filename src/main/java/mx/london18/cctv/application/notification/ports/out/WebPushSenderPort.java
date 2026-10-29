package mx.london18.cctv.application.notification.ports.out;

import java.util.Map;
import mx.london18.cctv.application.notification.model.PushSubscription;

public interface WebPushSenderPort {

    /** Return true when the provider confirms this subscription has expired. */
    boolean send(PushSubscription subscription, String title, String message,
            Map<String, Object> options);
}

