package mx.london18.cctv.adapters.out.persistence.mongo.document.properties;

import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "config_channel_notifiers")
public record ChannelNotifierDocument(@Id String id,

                String notificationType,

                String channel,

                Boolean enabled,

                String schedule,

                Map<String, Object> configuration,

                Map<String, String> payload) {

}
