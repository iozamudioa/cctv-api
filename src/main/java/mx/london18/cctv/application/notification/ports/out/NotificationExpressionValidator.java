package mx.london18.cctv.application.notification.ports.out;

import java.util.Map;

public interface NotificationExpressionValidator {

    void validate(String notificationType, Map<String, String> expressions);

}
