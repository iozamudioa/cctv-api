package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.IntegrationMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.IntegrationMongoRepository;
import mx.london18.cctv.application.properties.ports.out.IntegrationRepositoryPort;
import mx.london18.cctv.domain.model.configuration.Integration;

@Component
@Slf4j
@RequiredArgsConstructor
public class IntegrationPersistenceAdapter implements IntegrationRepositoryPort {

    private final IntegrationMongoRepository integrationMongoRepository;
    private final IntegrationMongoMapper integrationMongoMapper;

    @Override
    public List<Integration> findAll() {
        return integrationMongoRepository.findAll().stream().map(integrationMongoMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Integration> findById(String id) {
        return integrationMongoRepository.findById(id).map(integrationMongoMapper::toDomain);
    }

}
