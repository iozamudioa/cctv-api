package mx.london18.cctv.domain.model;

import java.time.Instant;
import mx.london18.cctv.application.flight.command.RegisterFlightCommand;
import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.Airport;
import mx.london18.cctv.domain.model.flight.Info;
import mx.london18.cctv.domain.model.flight.Metadata;
import mx.london18.cctv.domain.model.flight.Position;
import mx.london18.cctv.domain.model.flight.Times;
import mx.london18.cctv.domain.model.flight.Tracking;

public record Flight(

                String id,

                Instant createdAt,

                Instant updatedAt,

                String version,

                Tracking tracking,

                Info info,

                Aircraft aircraft,

                Position position,

                Airport origin,

                Airport destination,

                Times times,

                Metadata metadata

) {


        public Flight(String id, Instant createdAt, Instant updatedAt, String version,
                        RegisterFlightCommand command, Aircraft aircraft, Metadata metadata) {

                this(id, createdAt, updatedAt, version, command.tracking(), command.info(),
                                aircraft, command.position(), command.origin(),
                                command.destination(), command.times(), metadata);
        }

        public Flight setMetadata(Flight flight, Metadata metadata) {
                return new Flight(flight.id(), flight.createdAt(), flight.updatedAt(),
                                flight.version(), flight.tracking(), flight.info(),
                                flight.aircraft(), flight.position(), flight.origin(),
                                flight.destination(), flight.times(), metadata);
        }

}
