package mx.london18.cctv.adapters.out.notification.policy;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.notification.constants.NotificationConfigurationKeys;
import mx.london18.cctv.application.notification.model.Notification;

@Component
public class ScheduleChannelPolicy implements ChannelPolicy {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public boolean supports(Map<String, Object> configuration) {
        return configuration.containsKey(NotificationConfigurationKeys.SCHEDULE);
    }

    @Override
    public boolean allow(String channelName, Notification notification,
            Map<String, Object> configuration) {

        String schedule = (String) configuration.get(NotificationConfigurationKeys.SCHEDULE);

        return isAllowed(schedule);
    }

    private boolean isAllowed(String schedule) {

        if (schedule == null || schedule.isBlank()) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();

        return Arrays.stream(schedule.split(";")).map(String::trim)
                .anyMatch(rule -> matches(rule, now));
    }

    private boolean matches(String rule, LocalDateTime now) {

        String[] parts = rule.split("\\s+");

        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid schedule: " + rule);
        }

        String daysExpression = parts[0];
        String hoursExpression = parts[1];

        return matchesDay(daysExpression, now.getDayOfWeek())
                && matchesTime(hoursExpression, now.toLocalTime());
    }

    private boolean matchesDay(String expression, DayOfWeek currentDay) {

        if ("DAILY".equalsIgnoreCase(expression)) {
            return true;
        }

        String[] range = expression.split("-");

        if (range.length == 1) {
            return currentDay == parseDay(range[0]);
        }

        if (range.length != 2) {
            throw new IllegalArgumentException("Invalid day range: " + expression);
        }

        DayOfWeek from = parseDay(range[0]);
        DayOfWeek to = parseDay(range[1]);

        int current = currentDay.getValue();
        int start = from.getValue();
        int end = to.getValue();

        // MON-FRI
        if (start <= end) {
            return current >= start && current <= end;
        }

        // FRI-MON, por ejemplo
        return current >= start || current <= end;
    }

    private boolean matchesTime(String expression, LocalTime currentTime) {

        String[] range = expression.split("-");

        if (range.length != 2) {
            throw new IllegalArgumentException("Invalid time range: " + expression);
        }

        LocalTime from = LocalTime.parse(range[0], TIME_FORMAT);

        LocalTime to = LocalTime.parse(range[1], TIME_FORMAT);

        // Ejemplo: 09:00-18:00
        // Incluye 09:00 e incluye 18:00
        if (from.isBefore(to)) {
            return !currentTime.isBefore(from) && !currentTime.isAfter(to);
        }

        // Ejemplo: 22:00-06:00
        // Incluye también ambos extremos
        if (from.isAfter(to)) {
            return !currentTime.isBefore(from) || !currentTime.isAfter(to);
        }

        // 00:00-00:00 => todo el día
        return true;
    }

    private DayOfWeek parseDay(String value) {

        return switch (value.trim().toUpperCase()) {
            case "MON" -> DayOfWeek.MONDAY;
            case "TUE" -> DayOfWeek.TUESDAY;
            case "WED" -> DayOfWeek.WEDNESDAY;
            case "THU" -> DayOfWeek.THURSDAY;
            case "FRI" -> DayOfWeek.FRIDAY;
            case "SAT" -> DayOfWeek.SATURDAY;
            case "SUN" -> DayOfWeek.SUNDAY;

            default -> throw new IllegalArgumentException("Invalid day: " + value);
        };
    }
}
