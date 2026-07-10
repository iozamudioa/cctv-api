package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.FlightDocument;
import mx.london18.cctv.domain.model.Flight;

@Component
public class FlightMongoMapper {

    public Flight toDomain(FlightDocument document) {
        return new Flight(document.id(), document.aircraftCode(), document.airline(),
                document.altitude(), document.callsign(), document.destination(),
                document.destinationCountryCode(), document.destinationName(), document.distance(),
                document.flightNumber(), document.idFlightRadar(), document.isAmericaAircraft(),
                document.isHeavy(), document.model(), document.origin(),
                document.originCountryCode(), document.originName(), document.photo(),
                document.registration(), document.speed(), document.timestamp(), document.uri());
    }

    public FlightDocument toDocument(Flight flight) {
        return new FlightDocument(flight.id(), flight.aircraftCode(), flight.airline(),
                flight.altitude(), flight.callsign(), flight.destination(),
                flight.destinationCountryCode(), flight.destinationName(), flight.distance(),
                flight.flightNumber(), flight.idFlightRadar(), flight.isAmericaAircraft(),
                flight.isHeavy(), flight.model(), flight.origin(), flight.originCountryCode(),
                flight.originName(), flight.photo(), flight.registration(), flight.speed(),
                flight.timestamp(), flight.uri());
    }


}
