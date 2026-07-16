package mx.london18.cctv;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Utility {

    public static final DateTimeFormatter FORMATTER_DDMMYY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    public static Instant fromEpochSeconds(Long epochSeconds) {
        return epochSeconds == null ? null : Instant.ofEpochSecond(epochSeconds);
    }

    public static String formatDisplayTime(Instant instant) {
        return instant == null ? null : FORMATTER_DDMMYY.format(instant);
    }

    public static Integer speedInKmh(Double groundSpeed) {
        return groundSpeed == null ? null : (int) (groundSpeed * 1.852);
    }

    public static Integer altitudeInMeters(Double altitude) {
        return altitude == null ? null : (int) Math.round(altitude * 0.3048);
    }

    public static String normalizeUrl(String url) {
        if (url == null) {
            return null;
        }

        if (url.startsWith("https:https://")) {
            url = url.replace("https:https://", "https://");
        }

        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        return "https://" + url;
    }

}
