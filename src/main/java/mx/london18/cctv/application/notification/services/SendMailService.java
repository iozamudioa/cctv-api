package mx.london18.cctv.application.notification.services;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.commands.SendMailCommand;
import mx.london18.cctv.application.notification.ports.in.SendMailUseCase;
import mx.london18.cctv.application.notification.ports.out.MailSenderPort;

@Service
@RequiredArgsConstructor
public class SendMailService implements SendMailUseCase {

    private final MailSenderPort mailSender;

    @Override
    public void send(SendMailCommand command) {
        if (command.from() == null || command.from().isBlank()) {
            throw new IllegalArgumentException("Email integration requires 'from'");
        }
        if (command.subject() == null || command.subject().isBlank()) {
            throw new IllegalArgumentException("Email notification requires 'subject'");
        }
        if (command.body() == null || command.body().isBlank()) {
            throw new IllegalArgumentException("Email notification requires a message body");
        }
        if (command.to().isEmpty() && command.cc().isEmpty() && command.bcc().isEmpty()) {
            throw new IllegalArgumentException("Email notification requires a recipient");
        }

        mailSender.send(command);
    }
}
