package mx.london18.cctv.adapters.out.notification.homeassistant.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;
import mx.london18.cctv.adapters.out.notification.homeassistant.dto.HomeAssistantWebhook;


@ConfigurationProperties(prefix = "homeassistant")
@Getter
@Setter
public class HomeAssistantProperties {


    private String url;
    private Map<String, HomeAssistantWebhook> webhooks = new HashMap<>();

}
