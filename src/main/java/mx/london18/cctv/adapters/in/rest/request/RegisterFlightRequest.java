package mx.london18.cctv.adapters.in.rest.request;

import java.time.OffsetDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RegisterFlightRequest(String airline, Integer altitude, String callsign,
                String destination,

                @JsonProperty("destination_country_code") String destinationCountryCode,

                @JsonProperty("destination_name") String destinationName,

                String displayTime,

                Double distance,

                String flightNumber,

                String id,

                Boolean isAmericaAircraft, Boolean isHeavy,

                String model, String origin,

                @JsonProperty("origin_country_code") String originCountryCode,

                @JsonProperty("origin_name") String originName,

                String photo, String registration,

                Integer speed,

                OffsetDateTime timestamp,

                String uri) {

}
