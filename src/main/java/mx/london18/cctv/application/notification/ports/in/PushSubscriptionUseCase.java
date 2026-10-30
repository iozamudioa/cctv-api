package mx.london18.cctv.application.notification.ports.in;

import java.util.List;
import java.util.Optional;
import mx.london18.cctv.application.notification.commands.FindPushSubscriptionsQuery;
import mx.london18.cctv.application.notification.commands.RegisterPushSubscriptionCommand;
import mx.london18.cctv.application.notification.model.PushSubscription;

public interface PushSubscriptionUseCase {
    String register(RegisterPushSubscriptionCommand command);
    void deactivate(String subscriberKey);
    Optional<PushSubscription> findById(String subscriberKey);
    List<PushSubscription> findAll(FindPushSubscriptionsQuery query);
}
