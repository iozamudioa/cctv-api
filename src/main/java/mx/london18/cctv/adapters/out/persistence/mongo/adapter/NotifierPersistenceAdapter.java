package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.NotifierMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.NotifierMongoRepository;
import mx.london18.cctv.application.properties.ports.out.NotifierRepositoryPort;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
@RequiredArgsConstructor
public class NotifierPersistenceAdapter implements NotifierRepositoryPort {

    private final NotifierMongoRepository repository;
    private final NotifierMongoMapper mapper;

    @Override
    public List<Notifier> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Notifier> findById(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Notifier save(Notifier channelNotifier) {
        return mapper.toDomain(repository.save(mapper.toEntity(channelNotifier)));
    }

}
