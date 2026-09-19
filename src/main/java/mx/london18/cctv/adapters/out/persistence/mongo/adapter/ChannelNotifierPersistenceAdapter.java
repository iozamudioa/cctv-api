package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.ChannelNotifierMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.ChannelNotifierMongoRepository;
import mx.london18.cctv.application.properties.ports.out.ChannelNotifierRepositoryPort;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

@Component
@RequiredArgsConstructor
public class ChannelNotifierPersistenceAdapter implements ChannelNotifierRepositoryPort {

    private final ChannelNotifierMongoRepository repository;
    private final ChannelNotifierMongoMapper mapper;

    @Override
    public List<ChannelNotifier> findAll() {

        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

}
