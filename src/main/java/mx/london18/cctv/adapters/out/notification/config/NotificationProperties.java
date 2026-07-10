package mx.london18.cctv.adapters.out.notification.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "notification")
@Getter
@Setter
public class NotificationProperties {

    /**
     * event -> channel -> arbitrary properties
     */
    private Map<String, Map<String, Map<String, Object>>> routes = new HashMap<>();

    public Map<String, Map<String, Object>> getChannels(String notificationType) {
        return routes.getOrDefault(notificationType, Map.of());
    }

}
