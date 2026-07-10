package mx.london18.cctv.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "cctv")
@Getter
@Setter
public class CctvProperties {

    private String publicUrl;


}
