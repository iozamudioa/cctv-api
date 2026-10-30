package mx.london18.cctv.adapters.out.notification.channel.webpush;

import java.net.URI;
import org.apache.http.util.EntityUtils;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Security;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.http.HttpResponse;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.config.WebPushSettings;
import mx.london18.cctv.application.notification.model.PushSubscription;
import mx.london18.cctv.application.notification.ports.out.WebPushSenderPort;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.Encoding;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebPushSenderAdapter implements WebPushSenderPort {

    private final WebPushSettings settings;
    private final ObjectMapper objectMapper;

    @Override
    public boolean send(PushSubscription subscription, String title, String message,
            Map<String, Object> options) {
        settings.requireConfigured();
        // Revalidate persisted endpoints before making an outbound HTTPS request.
        URI uri = URI.create(subscription.endpoint());
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || !settings.allowsHost(uri.getHost())
                || (uri.getPort() != -1 && uri.getPort() != 443)
                || uri.getUserInfo() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Web Push subscription endpoint is not allowed");
        }

        String url = pathOption(options, "url", "/");
        String icon = pathOption(options, "icon", null);
        int ttl = ttlOption(options);
        Map<String, Object> notificationPayload = new LinkedHashMap<>();
        notificationPayload.put("title", title);
        notificationPayload.put("message", message);
        notificationPayload.put("url", url);
        if (icon != null) {
            notificationPayload.put("icon", icon);
        }

        try {
            if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
                Security.addProvider(new BouncyCastleProvider());
            }
            VapidHeaderNormalizingPushService pushService = new VapidHeaderNormalizingPushService(
                    settings.publicKey(), settings.privateKey(), settings.subject());

            Notification notification = new Notification(
                    subscription.endpoint(), subscription.p256dh(), subscription.auth(),
                    objectMapper.writeValueAsString(notificationPayload)
                            .getBytes(StandardCharsets.UTF_8), ttl);
            // RFC 8291 format (5.1.2 defaults to legacy AESGCM for send(Notification)).
            HttpResponse response = pushService.send(notification, Encoding.AES128GCM);
            int status = response.getStatusLine().getStatusCode();
            if (status == 404 || status == 410) {
                return true;
            }
            if (status < 200 || status >= 300) {
                // FCM returns useful reasons, e.g. malformed VAPID Crypto-Key or
                // credentials not matching the original browser subscription.
                // Do not include endpoint tokens, payload or private keys in logs.
                String reason = providerFailureReason(response);
                log.warn("Web Push provider rejected notification: host={}, status={}, reason={}",
                        uri.getHost(), status, reason);
                throw new IllegalStateException(
                        "Web Push service rejected delivery: HTTP " + status
                                + (reason.isBlank() ? "" : " - " + reason));
            }
            log.info("Web Push accepted delivery for subscriberKey '{}', status {}",
                    subscription.subscriberKey(), status);
            return false;
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Web Push key or encryption failure", exception);
        } catch (IllegalStateException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Web Push delivery failure", exception);
        }
    }

    private String providerFailureReason(HttpResponse response) {
        if (response.getEntity() == null) {
            return "";
        }
        try {
            String text = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            String flattened = text.replaceAll("[\\r\\n\\t]+", " ").strip();
            return flattened.length() > 300 ? flattened.substring(0, 300) : flattened;
        } catch (Exception readFailure) {
            return "provider response could not be decoded";
        }
    }

    private int ttlOption(Map<String, Object> options) {
        Object value = options.get("ttl");
        if (value == null) {
            return 300;
        }
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("Web Push options.ttl must be a number");
        }
        int ttl = number.intValue();
        if (ttl < 0 || ttl > 86400 || ttl != number.doubleValue()) {
            throw new IllegalArgumentException("Web Push options.ttl must be 0 to 86400");
        }
        return ttl;
    }

    private String pathOption(Map<String, Object> options, String name, String fallback) {
        Object value = options.get(name);
        if (value == null) {
            return fallback;
        }
        if (!(value instanceof String text) || !text.startsWith("/")
                || text.startsWith("//") || text.contains("\\")
                || text.indexOf('\r') >= 0 || text.indexOf('\n') >= 0) {
            throw new IllegalArgumentException("Invalid Web Push options." + name);
        }
        return text;
    }
}

