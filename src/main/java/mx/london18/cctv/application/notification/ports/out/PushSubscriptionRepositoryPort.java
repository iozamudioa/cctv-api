package mx.london18.cctv.application.notification.ports.out;

import java.util.Optional;
import mx.london18.cctv.application.notification.model.PushSubscription;

public interface PushSubscriptionRepositoryPort {
    Optional<PushSubscription> findById(String subscriberKey);
    PushSubscription save(PushSubscription subscription);
}

