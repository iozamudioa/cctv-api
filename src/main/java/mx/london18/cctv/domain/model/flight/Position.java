package mx.london18.cctv.domain.model.flight;

public record Position(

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
