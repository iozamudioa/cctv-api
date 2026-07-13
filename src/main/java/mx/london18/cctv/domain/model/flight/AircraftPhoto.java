package mx.london18.cctv.domain.model.flight;

public record AircraftPhoto(String source, String thumbnail, String medium, String large,
                String photographer, String link) {

        public AircraftPhoto(String large, String medium, String thumbnail) {
                this(null, thumbnail, medium, large, null, null);
        }

        public static AircraftPhoto empty() {
                return new AircraftPhoto(null, null, null, null, null, null);
        }


}
