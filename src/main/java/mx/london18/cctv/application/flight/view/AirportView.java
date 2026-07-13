package mx.london18.cctv.application.flight.view;

public record AirportView(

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
