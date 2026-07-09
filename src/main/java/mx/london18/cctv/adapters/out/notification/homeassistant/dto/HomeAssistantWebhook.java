package mx.london18.cctv.adapters.out.notification.homeassistant.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HomeAssistantWebhook {
    private String uri;
    private String method;
}
