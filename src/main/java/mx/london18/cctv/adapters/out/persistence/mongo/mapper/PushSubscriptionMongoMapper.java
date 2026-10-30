package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.PushSubscriptionDocument;
import mx.london18.cctv.application.notification.model.PushSubscription;

@Component
public class PushSubscriptionMongoMapper {

    public PushSubscription toDomain(PushSubscriptionDocument document) {
        return new PushSubscription(document.subscriberKey(), document.appId(),
                document.endpoint(), document.p256dh(), document.auth(),
                document.active(), document.createdAt(), document.updatedAt(),
                document.device(), document.client(), document.externalUserId(),
                document.status());
    }

    public PushSubscriptionDocument toDocument(PushSubscription subscription) {
        return new PushSubscriptionDocument(subscription.subscriberKey(),
                subscription.appId(), subscription.endpoint(),
                subscription.p256dh(), subscription.auth(), subscription.active(),
                subscription.createdAt(), subscription.updatedAt(), subscription.device(),
                subscription.client(), subscription.externalUserId(), subscription.status());
    }
}
