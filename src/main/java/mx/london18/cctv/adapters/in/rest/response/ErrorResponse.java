package mx.london18.cctv.adapters.in.rest.response;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(Instant timestamp, int status, String error, String message,
        String path, List<ValidationError> details) {
}
