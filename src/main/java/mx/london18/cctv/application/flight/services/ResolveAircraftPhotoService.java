package mx.london18.cctv.application.flight.services;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.flight.ports.in.ResolveAircraftPhotoUseCase;
import mx.london18.cctv.application.flight.ports.out.AircraftInformationPort;
import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResolveAircraftPhotoService implements ResolveAircraftPhotoUseCase {

    private final AircraftInformationPort aircraftInformationPort;

    @Override
    public AircraftPhoto resolve(Aircraft aircraft) {

        AircraftPhoto photo = aircraft.photo();

        if (hasPhoto(photo)) {
            return photo;
        }

        log.info("Resolving photo for aircraft with ICAO24: {} and registration: {}",
                aircraft.icao24Bit(), aircraft.registration());

        return aircraftInformationPort.findPhotoByHex(aircraft.icao24Bit())
                .or(() -> aircraftInformationPort.findPhotoByRegistration(aircraft.registration()))
                .orElse(AircraftPhoto.empty());
    }

    private boolean hasPhoto(AircraftPhoto photo) {
        return photo != null
                && (photo.large() != null || photo.medium() != null || photo.thumbnail() != null);
    }

}
