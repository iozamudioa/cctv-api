package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

public record TrackingDocument(String externalId, String trackedByDevice, String squawk) {

}
