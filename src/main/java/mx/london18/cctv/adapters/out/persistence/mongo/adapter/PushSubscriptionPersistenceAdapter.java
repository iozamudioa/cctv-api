package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.document.PushSubscriptionDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.PushSubscriptionMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.PushSubscriptionMongoRepository;
import mx.london18.cctv.application.notification.commands.FindPushSubscriptionsQuery;
import mx.london18.cctv.application.notification.model.PushSubscription;
import mx.london18.cctv.application.notification.ports.out.PushSubscriptionRepositoryPort;

@Component
@RequiredArgsConstructor
public class PushSubscriptionPersistenceAdapter implements PushSubscriptionRepositoryPort {

    private final PushSubscriptionMongoRepository repository;
    private final PushSubscriptionMongoMapper mapper;
    private final MongoTemplate mongoTemplate;

    @Override
    public Optional<PushSubscription> findById(String subscriberKey) {
        return repository.findById(subscriberKey).map(mapper::toDomain);
    }

    @Override
    public List<PushSubscription> findAll(FindPushSubscriptionsQuery query) {
        Criteria criteria = Criteria.where("appId").is(query.appId());
        if (query.deviceId() != null) {
            criteria.and("device.deviceId").is(query.deviceId());
        }
        if (query.externalUserId() != null) {
            criteria.and("externalUserId").is(query.externalUserId());
        }
        if (query.origin() != null) {
            criteria.and("client.origin").is(query.origin());
        }
        if (query.active() != null) {
            criteria.and("active").is(query.active());
        }

        Query mongoQuery = new Query(criteria)
                .with(Sort.by(Sort.Direction.DESC, "updatedAt"))
                .skip((long) query.page() * query.size())
                .limit(query.size());
        return mongoTemplate.find(mongoQuery, PushSubscriptionDocument.class).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public PushSubscription save(PushSubscription subscription) {
        return mapper.toDomain(repository.save(mapper.toDocument(subscription)));
    }
}
