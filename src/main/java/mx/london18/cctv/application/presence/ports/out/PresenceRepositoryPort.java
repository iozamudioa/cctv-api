package mx.london18.cctv.application.presence.ports.out;

import java.util.Optional;
import mx.london18.cctv.domain.model.presence.Presence;
import mx.london18.cctv.domain.model.presence.PresenceType;

public interface PresenceRepositoryPort {

    Presence save(Presence presence);

    Optional<Presence> findLatestByPersonAndTypeAndZone(String person, PresenceType type,
            String zone);

}
