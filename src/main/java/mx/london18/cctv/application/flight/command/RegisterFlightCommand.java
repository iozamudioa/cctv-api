package mx.london18.cctv.application.flight.command;

import mx.london18.cctv.domain.model.flight.Aircraft;
import mx.london18.cctv.domain.model.flight.Airport;
import mx.london18.cctv.domain.model.flight.Info;
import mx.london18.cctv.domain.model.flight.Position;
import mx.london18.cctv.domain.model.flight.Times;
import mx.london18.cctv.domain.model.flight.Tracking;

public record RegisterFlightCommand(

                Info info,

                Aircraft aircraft,

                Airport origin,

                Airport destination,

                Position position,

                Times times,

                Tracking tracking

) {
}
