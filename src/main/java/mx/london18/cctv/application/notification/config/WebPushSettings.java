package mx.london18.cctv.application.notification.config;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Global VAPID identity, kept in environment variables rather than MongoDB.
 * Registration endpoints are constrained to explicitly approved push-service hosts.
 */
@Component
public class WebPushSettings {

    private final String publicKey;
    private final String privateKey;
    private final String subject;
    private final Set<String> allowedHosts;

    public WebPushSettings(
            @Value("${WEB_PUSH_VAPID_PUBLIC_KEY:}") String publicKey,
            @Value("${WEB_PUSH_VAPID_PRIVATE_KEY:}") String privateKey,
            @Value("${WEB_PUSH_VAPID_SUBJECT:}") String subject,
            @Value("${WEB_PUSH_ALLOWED_HOSTS:fcm.googleapis.com,updates.push.services.mozilla.com,web.push.apple.com}") String hosts) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.subject = subject;
        this.allowedHosts = Arrays.stream(hosts.split(","))
                .map(String::trim)
                .map(host -> host.toLowerCase(Locale.ROOT))
                .filter(host -> !host.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean configured() {
        return !publicKey.isBlank() && !privateKey.isBlank()
                && (subject.startsWith("mailto:") || subject.startsWith("https://"));
    }

    public void requireConfigured() {
        if (!configured()) {
            throw new IllegalStateException("Web Push VAPID configuration is missing or invalid");
        }
    }

    public String publicKey() {
        return publicKey;
    }

    public String privateKey() {
        return privateKey;
    }

    public String subject() {
        return subject;
    }

    public boolean allowsHost(String host) {
        return host != null && allowedHosts.contains(host.toLowerCase(Locale.ROOT));
    }
}

