package mx.london18.cctv.domain.model.flight;

public record Tracking(

        String externalId,

        String trackedByDevice,

        String squawk) {

}
