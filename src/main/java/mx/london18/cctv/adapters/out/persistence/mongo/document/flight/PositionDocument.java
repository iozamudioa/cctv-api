package mx.london18.cctv.adapters.out.persistence.mongo.document.flight;

public record PositionDocument(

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
