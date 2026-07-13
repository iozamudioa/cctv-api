package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

public record AircraftDocument(

                String category,

                String code,

                String icao24Bit,

                String model,

                String registration,

                AircraftPhotoDocument photo) {

}
