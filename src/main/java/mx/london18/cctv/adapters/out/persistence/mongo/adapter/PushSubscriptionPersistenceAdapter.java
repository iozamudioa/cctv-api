package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.PushSubscriptionMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.PushSubscriptionMongoRepository;
import mx.london18.cctv.application.notification.model.PushSubscription;
import mx.london18.cctv.application.notification.ports.out.PushSubscriptionRepositoryPort;

@Component
@RequiredArgsConstructor
public class PushSubscriptionPersistenceAdapter implements PushSubscriptionRepositoryPort {

    private final PushSubscriptionMongoRepository repository;
    private final PushSubscriptionMongoMapper mapper;

    @Override
    public Optional<PushSubscription> findById(String subscriberKey) {
        return repository.findById(subscriberKey).map(mapper::toDomain);
    }

    @Override
    public PushSubscription save(PushSubscription subscription) {
        return mapper.toDomain(repository.save(mapper.toDocument(subscription)));
    }
}

