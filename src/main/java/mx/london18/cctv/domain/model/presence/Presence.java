package mx.london18.cctv.domain.model.presence;

import java.time.LocalDateTime;

public record Presence(String person, String source, PresenceType type, LocalDateTime occurredAt,
        String zone) {

}
