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
        long seconds = duration.toSecondsPart();

        if (hours > 0) {
            return "%d horas y %d minutos".formatted(hours, minutes);
        }

        if (minutes > 0) {
            return "%d minutos".formatted(minutes);
        }

        return "%d segundos".formatted(seconds);
    }

}
