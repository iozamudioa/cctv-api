package mx.london18.cctv.application.notification.ports.in;

import mx.london18.cctv.application.notification.commands.RegisterPushSubscriptionCommand;

public interface PushSubscriptionUseCase {
    String register(RegisterPushSubscriptionCommand command);
    void deactivate(String subscriberKey);
}

