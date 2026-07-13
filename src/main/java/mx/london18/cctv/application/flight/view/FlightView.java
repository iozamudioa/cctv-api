package mx.london18.cctv.application.flight.view;

public record FlightView(

        String id,

        InfoView info,

        AircraftView aircraft,

        PositionView position,

        AirportView origin,

        AirportView destination,

        TimesView times,

        MetadataView metadata,

        String displayTime,

        String trackUrl


) {

}
