package mx.london18.cctv.domain.model;

import java.time.Instant;

public record Image(String id, String cameraId, ImageLocation location, Instant createdAt) {
}
