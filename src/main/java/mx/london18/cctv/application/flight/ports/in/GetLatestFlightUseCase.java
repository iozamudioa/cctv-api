package mx.london18.cctv.application.flight.ports.in;

import mx.london18.cctv.domain.model.Flight;

public interface GetLatestFlightUseCase {

    Flight getLatest();

}
