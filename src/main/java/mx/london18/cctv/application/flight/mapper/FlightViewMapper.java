package mx.london18.cctv.application.flight.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.Utility;
import mx.london18.cctv.application.flight.view.AircraftPhotoView;
import mx.london18.cctv.application.flight.view.AircraftView;
import mx.london18.cctv.application.flight.view.AirportView;
import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.application.flight.view.InfoView;
import mx.london18.cctv.application.flight.view.MetadataView;
import mx.london18.cctv.application.flight.view.PositionView;
import mx.london18.cctv.application.flight.view.TimesView;
import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.AircraftPhoto;
import mx.london18.cctv.domain.model.flight.Airport;
import mx.london18.cctv.domain.model.flight.Flight;
import mx.london18.cctv.domain.model.flight.Info;
import mx.london18.cctv.domain.model.flight.Metadata;
import mx.london18.cctv.domain.model.flight.Position;
import mx.london18.cctv.domain.model.flight.Times;

@Component
public class FlightViewMapper {

        public FlightView toView(Flight flight) {

                Info info = flight.info();

                InfoView infoView =
                                new InfoView(info.flightNumber(), info.callsign(), info.airline());

                Aircraft aircraft = flight.aircraft();
                AircraftPhoto aircraftPhoto = aircraft.photo();

                AircraftPhotoView aircraftPhotoView = new AircraftPhotoView(aircraftPhoto.source(),
                                aircraftPhoto.thumbnail(), aircraftPhoto.medium(),
                                aircraftPhoto.large(), aircraftPhoto.photographer(),
                                aircraftPhoto.link());

                AircraftView aircraftView = new AircraftView(aircraft.category(), aircraft.code(),
                                aircraft.icao24Bit(), aircraft.model(), aircraft.registration(),
                                aircraftPhotoView);

                Position position = flight.position();

                PositionView positionView = new PositionView(position.latitude(),
                                position.longitude(), position.altitude(), position.groundSpeed(),
                                position.verticalSpeed(), position.heading(), position.distance(),
                                position.closestDistance(), position.onGround());

                Airport origin = flight.origin();

                AirportView originView = new AirportView(origin.codeIata(), origin.codeIcao(),
                                origin.name(), origin.city(), origin.countryCode(),
                                origin.countryName(), origin.latitude(), origin.longitude(),
                                origin.terminal(), origin.timezoneAbbr(), origin.timezoneOffset());

                Airport destination = flight.destination();

                AirportView destinationView = new AirportView(destination.codeIata(),
                                destination.codeIcao(), destination.name(), destination.city(),
                                destination.countryCode(), destination.countryName(),
                                destination.latitude(), destination.longitude(),
                                destination.terminal(), destination.timezoneAbbr(),
                                destination.timezoneOffset());

                Times times = flight.times();

                TimesView timesView = new TimesView(times.scheduledDeparture(),
                                times.estimatedDeparture(), times.realDeparture(),
                                times.scheduledArrival(), times.estimatedArrival(),
                                times.realArrival());

                Metadata metadata = flight.metadata();

                MetadataView metadataView = new MetadataView(metadata.heavyAircraft(),
                                metadata.americaAircraft(), metadata.militaryAircraft(),
                                metadata.speedKmh(), metadata.altitudeMts(), metadata.detectedAt(),
                                metadata.detectedAt());

                String displayTime = Utility.formatDisplayTime(metadata.detectedAt());


                String pathsVariable = flight.info().callsign() != null
                                ? flight.info().callsign() + "/" + flight.tracking().externalId()
                                : flight.tracking().externalId();

                String trackUrl = "https://fr24.com/" + pathsVariable;


                return new FlightView(flight.id(), infoView, aircraftView, positionView, originView,
                                destinationView, timesView, metadataView, displayTime, trackUrl);

        }


}
