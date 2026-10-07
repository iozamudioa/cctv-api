package mx.london18.cctv.application.presence.view;

import java.time.Duration;
import mx.london18.cctv.domain.model.presence.Presence;

public record PresenceView(Presence presence, Duration duration) {

    public String formattedDuration() {
        if (duration == null) {
            return "";
        }
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        if (hours > 0) {
            return String.format("%d horas y %d minutos", hours, minutes);
        }
        return String.format("%d minutos", minutes);

    }

}
