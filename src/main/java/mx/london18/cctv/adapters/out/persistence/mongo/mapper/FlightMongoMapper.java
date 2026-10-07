package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.FlightDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.AircraftDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.AircraftPhotoDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.AirlineDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.AirportDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.FlightInfoDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.FlightMetadataDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.FlightTimesDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.PositionDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.document.flight.TrackingDocument;
import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;
import mx.london18.cctv.domain.model.flight.Airline;
import mx.london18.cctv.domain.model.flight.Airport;
import mx.london18.cctv.domain.model.flight.Flight;
import mx.london18.cctv.domain.model.flight.Info;
import mx.london18.cctv.domain.model.flight.Metadata;
import mx.london18.cctv.domain.model.flight.Position;
import mx.london18.cctv.domain.model.flight.Times;
import mx.london18.cctv.domain.model.flight.Tracking;

@Component
public class FlightMongoMapper {

        public Flight toDomain(FlightDocument document) {


                TrackingDocument trackingDocument = document.tracking();

                Tracking tracking = new Tracking(trackingDocument.externalId(),
                                trackingDocument.trackedByDevice(), trackingDocument.squawk());

                FlightInfoDocument flightInfoDocument = document.info();

                AirlineDocument airlineDocument = flightInfoDocument.airline();

                Airline airline = new Airline(airlineDocument.name(), airlineDocument.shortName(),
                                airlineDocument.iata(), airlineDocument.icao());

                Info info = new Info(flightInfoDocument.flightNumber(),
                                flightInfoDocument.callsign(), airline);

                AircraftDocument aircraftDocument = document.aircraft();

                AircraftPhotoDocument aircraftPhotoDocument = aircraftDocument.photo();

                AircraftPhoto aircraftPhoto = new AircraftPhoto(aircraftPhotoDocument.source(),
                                aircraftPhotoDocument.thumbnail(), aircraftPhotoDocument.medium(),
                                aircraftPhotoDocument.large(), aircraftPhotoDocument.photographer(),
                                aircraftPhotoDocument.link());

                Aircraft aircraft = new Aircraft(aircraftDocument.category(),
                                aircraftDocument.code(), aircraftDocument.icao24Bit(),
                                aircraftDocument.model(), aircraftDocument.registration(),
                                aircraftPhoto);

                PositionDocument positionDocument = document.position();

                Position position = new Position(positionDocument.latitude(),
                                positionDocument.longitude(), positionDocument.altitude(),
                                positionDocument.groundSpeed(), positionDocument.verticalSpeed(),
                                positionDocument.heading(), positionDocument.distance(),
                                positionDocument.closestDistance(), positionDocument.onGround());

                AirportDocument originDocument = document.origin();

                Airport origin = new Airport(originDocument.codeIata(), originDocument.codeIcao(),
                                originDocument.name(), originDocument.city(),
                                originDocument.countryCode(), originDocument.countryName(),
                                originDocument.latitude(), originDocument.longitude(),
                                originDocument.terminal(), originDocument.timezoneAbbr(),
                                originDocument.timezoneOffset());

                AirportDocument destinationDocument = document.destination();

                Airport destination = new Airport(destinationDocument.codeIata(),
                                destinationDocument.codeIcao(), destinationDocument.name(),
                                destinationDocument.city(), destinationDocument.countryCode(),
                                destinationDocument.countryName(), destinationDocument.latitude(),
                                destinationDocument.longitude(), destinationDocument.terminal(),
                                destinationDocument.timezoneAbbr(),
                                destinationDocument.timezoneOffset());

                FlightTimesDocument timesDocument = document.times();

                Times times = new Times(timesDocument.scheduledDeparture(),
                                timesDocument.estimatedDeparture(), timesDocument.realDeparture(),
                                timesDocument.scheduledArrival(), timesDocument.estimatedArrival(),
                                timesDocument.realArrival());

                FlightMetadataDocument metadataDocument = document.metadata();

                Metadata metadata = new Metadata(metadataDocument.heavyAircraft(),
                                metadataDocument.americaAircraft(),
                                metadataDocument.militaryAircraft(), metadataDocument.speedKmh(),
                                metadataDocument.altitudeMts(), metadataDocument.detectedAt(),
                                metadataDocument.lastDetectedAt());

                return new Flight(document.id(), document.createdAt(), document.updatedAt(),
                                document.version(), tracking, info, aircraft, position, origin,
                                destination, times, metadata);
        }

        public FlightDocument toDocument(Flight flight) {

                Tracking tracking = flight.tracking();

                TrackingDocument trackingDocument = new TrackingDocument(tracking.externalId(),
                                tracking.trackedByDevice(), tracking.squawk());

                Info info = flight.info();

                Airline airline = info.airline();

                AirlineDocument airlineDocument = new AirlineDocument(airline.name(),
                                airline.shortName(), airline.iata(), airline.icao());

                FlightInfoDocument flightInfoDocument = new FlightInfoDocument(info.flightNumber(),
                                info.callsign(), airlineDocument);

                Aircraft aircraft = flight.aircraft();

                AircraftPhoto aircraftPhoto = aircraft.photo();

                AircraftPhotoDocument aircraftPhotoDocument = new AircraftPhotoDocument(
                                aircraftPhoto.source(), aircraftPhoto.thumbnail(),
                                aircraftPhoto.medium(), aircraftPhoto.large(),
                                aircraftPhoto.photographer(), aircraftPhoto.link());

                AircraftDocument aircraftDocument = new AircraftDocument(aircraft.category(),
                                aircraft.code(), aircraft.icao24Bit(), aircraft.model(),
                                aircraft.registration(), aircraftPhotoDocument);

                Position position = flight.position();

                PositionDocument positionDocument = new PositionDocument(position.latitude(),
                                position.longitude(), position.altitude(), position.groundSpeed(),
                                position.verticalSpeed(), position.heading(), position.distance(),
                                position.closestDistance(), position.onGround());

                Airport origin = flight.origin();

                AirportDocument originDocument = new AirportDocument(origin.codeIata(),
                                origin.codeIcao(), origin.name(), origin.city(),
                                origin.countryCode(), origin.countryName(), origin.latitude(),
                                origin.longitude(), origin.terminal(), origin.timezoneAbbr(),
                                origin.timezoneOffset());

                Airport destination = flight.destination();

                AirportDocument destinationDocument = new AirportDocument(destination.codeIata(),
                                destination.codeIcao(), destination.name(), destination.city(),
                                destination.countryCode(), destination.countryName(),
                                destination.latitude(), destination.longitude(),
                                destination.terminal(), destination.timezoneAbbr(),
                                destination.timezoneOffset());

                Times times = flight.times();

                FlightTimesDocument timesDocument = new FlightTimesDocument(
                                times.scheduledDeparture(), times.estimatedDeparture(),
                                times.realDeparture(), times.scheduledArrival(),
                                times.estimatedArrival(), times.realArrival());

                Metadata metadata = flight.metadata();

                FlightMetadataDocument metadataDocument = new FlightMetadataDocument(
                                metadata.heavyAircraft(), metadata.americaAircraft(),
                                metadata.militaryAircraft(), metadata.speedKmh(),
                                metadata.altitudeMts(), metadata.detectedAt(),
                                metadata.lastDetectedAt());

                return new FlightDocument(flight.id(), flight.createdAt(), flight.updatedAt(),
                                flight.version(), trackingDocument, flightInfoDocument,
                                aircraftDocument, positionDocument, originDocument,
                                destinationDocument, timesDocument, metadataDocument);

        }


}
