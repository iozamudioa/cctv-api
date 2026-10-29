package mx.london18.cctv.adapters.out.notification.channel.email;

import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.Properties;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.commands.SendMailCommand;
import mx.london18.cctv.application.notification.ports.out.MailSenderPort;

/**
 * One SMTP transport per delivery: its connection settings come from the Integration,
 * not from a global spring.mail.* account or from the request's recipient.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SmtpMailAdapter implements MailSenderPort {

    private final Environment environment;

    @Override
    public void send(SendMailCommand command) {
        Map<String, Object> configuration = command.configuration();
        String host = required(configuration, "host");
        int port = integer(configuration, "port", 587);
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid SMTP port");
        }

        boolean auth = bool(configuration, "auth", true);
        boolean ssl = bool(configuration, "ssl", false);
        boolean startTls = bool(configuration, "startTls", !ssl);
        if (ssl && startTls) {
            throw new IllegalArgumentException("SMTP 'ssl' and 'startTls' cannot both be enabled");
        }

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setProtocol("smtp");
        sender.setDefaultEncoding("UTF-8");

        if (auth) {
            String username = required(configuration, "username");
            String passwordEnv = required(configuration, "passwordEnv");
            String password = environment.getProperty(passwordEnv);
            if (password == null || password.isBlank()) {
                throw new IllegalStateException("SMTP password environment variable is missing: "
                        + passwordEnv);
            }
            sender.setUsername(username);
            sender.setPassword(password);
        }

        Properties properties = new Properties();
        properties.setProperty("mail.smtp.auth", Boolean.toString(auth));
        properties.setProperty("mail.smtp.starttls.enable", Boolean.toString(startTls));
        properties.setProperty("mail.smtp.starttls.required",
                Boolean.toString(startTls && bool(configuration, "startTlsRequired", true)));
        properties.setProperty("mail.smtp.ssl.enable", Boolean.toString(ssl));
        properties.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        properties.setProperty("mail.smtp.connectiontimeout",
                Integer.toString(integer(configuration, "connectionTimeoutMs", 10000)));
        properties.setProperty("mail.smtp.timeout",
                Integer.toString(integer(configuration, "timeoutMs", 10000)));
        properties.setProperty("mail.smtp.writetimeout",
                Integer.toString(integer(configuration, "writeTimeoutMs", 10000)));
        sender.setJavaMailProperties(properties);

        try {
            MimeMessage mimeMessage = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, "UTF-8");
            helper.setValidateAddresses(true);

            if (command.fromName() != null && !command.fromName().isBlank()) {
                helper.setFrom(command.from(), command.fromName());
            } else {
                helper.setFrom(command.from());
            }
            if (command.replyTo() != null && !command.replyTo().isBlank()) {
                helper.setReplyTo(command.replyTo());
            }
            if (!command.to().isEmpty()) {
                helper.setTo(command.to().toArray(String[]::new));
            }
            if (!command.cc().isEmpty()) {
                helper.setCc(command.cc().toArray(String[]::new));
            }
            if (!command.bcc().isEmpty()) {
                helper.setBcc(command.bcc().toArray(String[]::new));
            }
            helper.setSubject(command.subject());
            helper.setText(command.body(), command.html());

            sender.send(mimeMessage);
            log.info("SMTP accepted email notification for integration '{}' ({} recipients)",
                    command.integrationId(),
                    command.to().size() + command.cc().size() + command.bcc().size());
        } catch (MessagingException | UnsupportedEncodingException exception) {
            throw new IllegalStateException(
                    "Could not prepare email for integration '" + command.integrationId() + "'",
                    exception);
        }
    }

    private String required(Map<String, Object> configuration, String name) {
        Object value = configuration.get(name);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IllegalArgumentException("Missing SMTP integration setting: " + name);
        }
        return text;
    }

    private boolean bool(Map<String, Object> configuration, String name, boolean fallback) {
        Object value = configuration.get(name);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        if (value instanceof String text
                && (text.equalsIgnoreCase("true") || text.equalsIgnoreCase("false"))) {
            return Boolean.parseBoolean(text);
        }
        throw new IllegalArgumentException("Invalid SMTP boolean setting: " + name);
    }

    private int integer(Map<String, Object> configuration, String name, int fallback) {
        Object value = configuration.get(name);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Invalid SMTP integer setting: " + name,
                        exception);
            }
        }
        throw new IllegalArgumentException("Invalid SMTP integer setting: " + name);
    }
}
