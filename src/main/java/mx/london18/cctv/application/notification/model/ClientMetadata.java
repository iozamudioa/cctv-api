package mx.london18.cctv.application.notification.model;

import java.util.List;

/** Origin and application metadata, never used as authentication credentials. */
public record ClientMetadata(
        String origin,
        String appVersion,
        List<String> tags) {

    public ClientMetadata {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
