package mx.london18.cctv.application.flight.view;

public record PositionView(

        Double latitude,

        Double longitude,

        Double altitude,

        Double groundSpeed,

        Double verticalSpeed,

        Integer heading,

        Double distance,

        Double closestDistance,

        Boolean onGround) {

}
