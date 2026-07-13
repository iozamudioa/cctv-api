package mx.london18.cctv.application.flight.ports.out;

import java.util.Optional;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;

public interface AircraftInformationPort {

    Optional<AircraftPhoto> findPhotoByHex(String hex);

    Optional<AircraftPhoto> findPhotoByRegistration(String registration);

}
