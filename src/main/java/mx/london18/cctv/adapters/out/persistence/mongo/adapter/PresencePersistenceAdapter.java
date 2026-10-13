package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.PresenceMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.PresenceMongoRepository;
import mx.london18.cctv.application.presence.ports.out.PresenceRepositoryPort;
import mx.london18.cctv.domain.model.presence.Presence;
import mx.london18.cctv.domain.model.presence.PresenceType;

@Component
@RequiredArgsConstructor
public class PresencePersistenceAdapter implements PresenceRepositoryPort {

    private final PresenceMongoRepository presenceMongoRepository;
    private final PresenceMongoMapper mapper;

    @Override
    public Presence save(Presence presence) {
        return mapper.toDomain(presenceMongoRepository.save(mapper.toDocument(presence)));
    }

    @Override
    public Optional<Presence> findLatestByPersonAndTypeAndZone(String person, PresenceType type,
            String zone) {
        return presenceMongoRepository
                .findTopByPersonAndTypeAndZoneOrderByOccurredAtDesc(person, type.name(), zone)
                .map(mapper::toDomain);
    }

}
