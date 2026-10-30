package mx.london18.cctv.application.notification.ports.out;

import java.util.List;
import java.util.Optional;
import mx.london18.cctv.application.notification.commands.FindPushSubscriptionsQuery;
import mx.london18.cctv.application.notification.model.PushSubscription;

public interface PushSubscriptionRepositoryPort {
    Optional<PushSubscription> findById(String subscriberKey);
    List<PushSubscription> findAll(FindPushSubscriptionsQuery query);
    PushSubscription save(PushSubscription subscription);
}
