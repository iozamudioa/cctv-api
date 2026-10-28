package mx.london18.cctv.application.notification.ports.in;

import mx.london18.cctv.application.notification.commands.SendNotificationCommand;

public interface SendNotificationUseCase {

    void send(SendNotificationCommand command);
}
