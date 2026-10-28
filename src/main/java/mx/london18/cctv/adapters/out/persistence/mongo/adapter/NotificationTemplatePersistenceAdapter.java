package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.NotificationTemplateMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.NotificationTemplateMongoRepository;
import mx.london18.cctv.application.notification.ports.out.NotificationTemplateRepositoryPort;
import mx.london18.cctv.domain.model.configuration.NotificationTemplate;

@Component
@RequiredArgsConstructor
public class NotificationTemplatePersistenceAdapter implements NotificationTemplateRepositoryPort {

    private final NotificationTemplateMongoRepository repository;
    private final NotificationTemplateMongoMapper mapper;

    @Override
    public Optional<NotificationTemplate> findById(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }
}
