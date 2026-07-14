package mx.london18.cctv.adapters.in.rest.request;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record RegisterFlightRequest(String aircraftCategory,

                String aircraftCode,

                String aircraftIcao24Bit,

                String aircraftModel,

                String aircraftPhotoLarge,

                String aircraftPhotoMedium,

                String aircraftPhotoSmall,

                String aircraftRegistration,

                String airline,

                String airlineIata,

                String airlineIcao,

                String airlineShort,

                String airportDestinationCity,

                String airportDestinationCodeIata,

                String airportDestinationCodeIcao,

                String airportDestinationCountryCode,

                String airportDestinationCountryName,

                Double airportDestinationLatitude,

                Double airportDestinationLongitude,

                String airportDestinationName,

                String airportDestinationTerminal,

                String airportDestinationTimezoneAbbr,

                Integer airportDestinationTimezoneOffset,

                String airportOriginCity,

                String airportOriginCodeIata,

                String airportOriginCodeIcao,

                String airportOriginCountryCode,

                String airportOriginCountryName,

                Double airportOriginLatitude,

                Double airportOriginLongitude,

                String airportOriginName,

                String airportOriginTerminal,

                String airportOriginTimezoneAbbr,

                Integer airportOriginTimezoneOffset,

                Double altitude,

                String callsign,

                Double closestDistance,

                Double distance,

                String flightNumber,

                Double groundSpeed,

                Integer heading,

                String id,

                Double latitude,

                Double longitude,

                Boolean onGround,

                String squawk,

                Long timeEstimatedArrival,

                Long timeEstimatedDeparture,

                Long timeRealArrival,

                Long timeRealDeparture,

                Long timeScheduledArrival,

                Long timeScheduledDeparture,

                String trackedByDevice,

                Double verticalSpeed) {
}
