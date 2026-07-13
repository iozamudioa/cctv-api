package mx.london18.cctv.adapters.out.flight.planespotters.dto;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Photo(String id, Thumbnail thumbnail, Thumbnail thumbnailLarge, String photographer,
                String link) {

}
