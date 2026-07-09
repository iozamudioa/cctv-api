package mx.london18.cctv.adapters.in.rest.response;

import java.time.Instant;

public record ImageEventResponse(String imageId, Instant createdAt, String imageUrl) {


}
