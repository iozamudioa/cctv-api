package mx.london18.cctv.application.flight.view;

public record AircraftView(

        String category,

        String code,

        String icao24Bit,

        String model,

        String registration,

        AircraftPhotoView photo) {

}
