package mx.london18.cctv.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

@ConfigurationProperties(prefix = "cctv.cors")
@Data
public class CorsProperties {

    private List<String> allowedOrigins = List.of();

    private List<String> allowedMethods = List.of();

    private List<String> allowedHeaders = List.of();

    private boolean allowCredentials = false;
}
