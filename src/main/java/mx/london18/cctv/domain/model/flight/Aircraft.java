package mx.london18.cctv.domain.model.flight;

public record Aircraft(

        String category,

        String code,

        String icao24Bit,

        String model,

        String registration,

        AircraftPhoto photo

) {

    public Aircraft enrichPhoto(AircraftPhoto photo) {
        return new Aircraft(category, code, icao24Bit, model, registration, photo);
    }

}
