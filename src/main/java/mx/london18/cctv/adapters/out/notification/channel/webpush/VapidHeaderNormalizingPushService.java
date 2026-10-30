package mx.london18.cctv.adapters.out.notification.channel.webpush;

import java.io.IOException;
import java.security.GeneralSecurityException;
import org.apache.http.Header;
import org.apache.http.client.methods.HttpPost;
import org.jose4j.lang.JoseException;
import nl.martijndwars.webpush.Encoding;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;

/**
 * Compatibility fix for web-push 5.1.2: its Crypto-Key header incorrectly
 * includes Base64URL padding. Chrome/FCM rejects that header with HTTP 403.
 *
 * The library's own VAPID JWT signature and payload encryption remain intact.
 * See https://github.com/web-push-libs/webpush-java/issues/216
 */
public final class VapidHeaderNormalizingPushService extends PushService {

    public VapidHeaderNormalizingPushService(String publicKey, String privateKey, String subject)
            throws GeneralSecurityException {
        super(publicKey, privateKey, subject);
    }

    @Override
    public HttpPost preparePost(Notification notification, Encoding encoding)
            throws GeneralSecurityException, IOException, JoseException {
        HttpPost request = super.preparePost(notification, encoding);
        Header cryptoKey = request.getFirstHeader("Crypto-Key");
        if (cryptoKey != null) {
            // Removes trailing '=' from Base64URL values, preserving the
            // key=value separators and semicolon-separated parameters.
            String corrected = cryptoKey.getValue().replaceAll("=+(?=;|$)", "");
            request.setHeader("Crypto-Key", corrected);
        }
        return request;
    }
}
