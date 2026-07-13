package mx.london18.cctv.adapters.out.flight.planespotters.mapper;

import java.util.Optional;
import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.flight.planespotters.dto.Photo;
import mx.london18.cctv.adapters.out.flight.planespotters.dto.PhotoResponse;
import mx.london18.cctv.adapters.out.flight.planespotters.dto.Thumbnail;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;

@Component
public class PlanespottersMapper {

    private static final String SOURCE = "PLANESPOTTERS";

    public Optional<AircraftPhoto> toDomain(PhotoResponse response) {

        if (response == null || response.photos() == null || response.photos().isEmpty()) {
            return Optional.empty();
        }

        Photo photo = response.photos().get(0);

        return Optional.of(new AircraftPhoto(SOURCE, src(photo.thumbnail()), null,
                src(photo.thumbnailLarge()), photo.photographer(), photo.link()));
    }

    private String src(Thumbnail thumbnail) {
        return thumbnail == null ? null : thumbnail.src();
    }

}
