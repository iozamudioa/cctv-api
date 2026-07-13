package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

public record AirportDocument(String codeIata, String codeIcao, String name, String city,
                String countryCode, String countryName, Double latitude, Double longitude,
                String terminal, String timezoneAbbr, Integer timezoneOffset) {

}
