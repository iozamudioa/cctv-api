package mx.london18.cctv.application.flight.ports.in;

import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;

public interface ResolveAircraftPhotoUseCase {

    AircraftPhoto resolve(Aircraft aircraft);

}
