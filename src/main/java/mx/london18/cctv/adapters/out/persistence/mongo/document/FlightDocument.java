package mx.london18.cctv.adapters.out.persistence.mongo.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "flights")
public record FlightDocument(@Id String id, String airline, int altitude, String callsign,
                String destination, String destinationCountryCode, String destinationName,
                double distance, String flightNumber, String idFlightRadar,
                boolean isAmericaAircraft, boolean isHeavy, String model, String origin,
                String originCountryCode, String originName, String photo, String registration,
                int speed, Instant timestamp, String uri) {

}
