package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

public record AircraftPhotoDocument(

        String source,

        String thumbnail,

        String medium,

        String large,

        String photographer,

        String link) {

}
