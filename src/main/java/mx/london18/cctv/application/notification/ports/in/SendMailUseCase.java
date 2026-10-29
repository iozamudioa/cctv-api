package mx.london18.cctv.application.notification.ports.in;

import mx.london18.cctv.application.notification.commands.SendMailCommand;

public interface SendMailUseCase {

    void send(SendMailCommand command);
}
