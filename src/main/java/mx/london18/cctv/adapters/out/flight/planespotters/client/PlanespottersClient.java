package mx.london18.cctv.adapters.out.flight.planespotters.client;

import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import mx.london18.cctv.adapters.out.flight.planespotters.config.PlanespottersProperties;
import mx.london18.cctv.adapters.out.flight.planespotters.dto.PhotoResponse;

@Component
public class PlanespottersClient {

    private final RestClient restClient;

    public PlanespottersClient(RestClient.Builder builder, PlanespottersProperties properties) {
        this.restClient = builder.baseUrl(properties.baseUrl())
                .defaultHeader(HttpHeaders.USER_AGENT, properties.userAgent()).build();
    }

    public Optional<PhotoResponse> findByHex(String hex) {
        return get("/pub/photos/hex/{hex}", hex);
    }

    public Optional<PhotoResponse> findByRegistration(String registration) {
        return get("/pub/photos/reg/{registration}", registration);
    }

    private Optional<PhotoResponse> get(String uri, String value) {
        try {
            PhotoResponse response =
                    restClient.get().uri(uri, value).retrieve().body(PhotoResponse.class);
            if (response == null) {
                return Optional.empty();
            }
            if (response.error() != null && !response.error().isBlank()) {
                return Optional.empty();
            }
            return Optional.of(response);
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }

}
