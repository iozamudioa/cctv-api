package mx.london18.cctv.config;

import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class RestClientConfig {

    @PostConstruct
    public void init() {
        log.info("ZoneId.systemDefault() = {}", ZoneId.systemDefault());
        log.info("user.timezone = {}", System.getProperty("user.timezone"));
    }

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    RestClient restClient(RestClient.Builder builder) {

        return builder.build();

    }

}
