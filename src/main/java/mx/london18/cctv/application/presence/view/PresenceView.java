package mx.london18.cctv.application.presence.view;

import java.time.Duration;
import mx.london18.cctv.domain.model.presence.Presence;


public record PresenceView(Presence presence, Duration duration) {

    public String formattedDuration() {
        if (duration == null) {
            return "";
        }

        long weeks = duration.toDays() / 7;
        long days = duration.toDays();
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();

        if (weeks > 0) {
            return "%d semanas, %d días, %d horas y %d minutos".formatted(weeks, days % 7, hours,
                    minutes);
        }

        if (days > 0) {
            return "%d días, %d horas y %d minutos".formatted(days, hours, minutes);
        }

        if (hours > 0) {
            return "%d horas y %d minutos".formatted(hours, minutes);
        }

        if (minutes > 0) {
            return "%d minutos".formatted(minutes);
        }

        return "%d segundos".formatted(seconds);
    }

}
