package mx.london18.cctv.application.notification.ports.out;

import java.util.Map;

public interface NotificationTextRenderer {

    String render(String expression, Map<String, Object> metadata);
}
