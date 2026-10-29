package mx.london18.cctv.application.notification.commands;

import java.util.List;
import java.util.Map;

/**
 * SMTP-independent application command. SMTP transport details remain behind MailSenderPort.
 */
public record SendMailCommand(
        String integrationId,
        String from,
        String fromName,
        String replyTo,
        List<String> to,
        List<String> cc,
        List<String> bcc,
        String subject,
        String body,
        boolean html,
        Map<String, Object> configuration) {
}
