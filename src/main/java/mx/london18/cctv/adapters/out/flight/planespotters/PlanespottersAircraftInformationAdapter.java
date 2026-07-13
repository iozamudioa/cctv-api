package mx.london18.cctv.adapters.out.flight.planespotters;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.flight.planespotters.client.PlanespottersClient;
import mx.london18.cctv.adapters.out.flight.planespotters.mapper.PlanespottersMapper;
import mx.london18.cctv.application.flight.ports.out.AircraftInformationPort;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;

@Component
@RequiredArgsConstructor
public class PlanespottersAircraftInformationAdapter implements AircraftInformationPort {

    private final PlanespottersClient client;
    private final PlanespottersMapper mapper;

    @Override
    public Optional<AircraftPhoto> findPhotoByHex(String hex) {
        return client.findByHex(hex).flatMap(mapper::toDomain);
    }

    @Override
    public Optional<AircraftPhoto> findPhotoByRegistration(String registration) {
        return client.findByRegistration(registration).flatMap(mapper::toDomain);
    }

}
