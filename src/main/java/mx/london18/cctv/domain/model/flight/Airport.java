package mx.london18.cctv.domain.model.flight;

public record Airport(

                String codeIata,

                String codeIcao,

                String name,

                String city,

                String countryCode,

                String countryName,

                Double latitude,

                Double longitude,

                String terminal,

                String timezoneAbbr,

                Integer timezoneOffset) {

}
