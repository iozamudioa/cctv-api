package mx.london18.cctv.application.notification.ports.out;

import mx.london18.cctv.application.notification.commands.SendMailCommand;

public interface MailSenderPort {

    void send(SendMailCommand command);
}
