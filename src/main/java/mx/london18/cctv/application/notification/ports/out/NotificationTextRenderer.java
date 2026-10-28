package mx.london18.cctv.application.notification.ports.out;

import java.util.Map;

public interface NotificationTextRenderer {

    String interpolate(String template, Map<String, Object> metadata);
}
