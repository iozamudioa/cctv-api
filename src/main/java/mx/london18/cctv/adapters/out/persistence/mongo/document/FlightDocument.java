package mx.london18.cctv.adapters.out.persistence.mongo.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.AircraftDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.AirportDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.FlightInfoDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.FlightMetadataDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.FlightTimesDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.PositionDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.TrackingDocument;

@Document(collection = "flights")
public record FlightDocument(

                @Id String id,

                Instant createdAt,

                Instant updatedAt,

                String version,

                TrackingDocument tracking,

                FlightInfoDocument info,

                AircraftDocument aircraft,

                PositionDocument position,

                AirportDocument origin,

                AirportDocument destination,

                FlightTimesDocument times,

                FlightMetadataDocument metadata) {

}
