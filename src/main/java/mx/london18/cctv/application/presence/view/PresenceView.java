package mx.london18.cctv.application.presence.view;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import mx.london18.cctv.domain.model.presence.Presence;


public record PresenceView(Presence presence, Duration duration) {

    public String formattedDuration() {
        if (duration == null) {
            return "";
        }

        long totalDays = duration.toDays();
        long weeks = totalDays / 7;
        long days = totalDays % 7;
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();

        List<String> parts = new ArrayList<>();

        if (weeks > 0) {
            parts.add(formatUnit(weeks, "semana", "semanas"));
        }
        if (days > 0) {
            parts.add(formatUnit(days, "día", "días"));
        }
        if (hours > 0) {
            parts.add(formatUnit(hours, "hora", "horas"));
        }
        if (minutes > 0) {
            parts.add(formatUnit(minutes, "minuto", "minutos"));
        }

        if (parts.isEmpty()) {
            parts.add(formatUnit(seconds, "segundo", "segundos"));
        }

        if (parts.size() == 1) {
            return parts.get(0);
        }

        return String.join(", ", parts.subList(0, parts.size() - 1)) + " y "
                + parts.get(parts.size() - 1);
    }

    private static String formatUnit(long value, String singular, String plural) {
        return value + " " + (value == 1 ? singular : plural);
    }

}
