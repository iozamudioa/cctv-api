package mx.london18.cctv.adapters.in.rest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.in.rest.mapper.FlightRestMapper;
import mx.london18.cctv.adapters.in.rest.request.RegisterFlightRequest;
import mx.london18.cctv.adapters.in.rest.response.RegisterFlightResponse;
import mx.london18.cctv.application.flight.ports.in.RegisterFlightUseCase;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightRestMapper flightRestMapper;
    private final RegisterFlightUseCase registerFlightUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterFlightResponse registerFlight(@RequestBody RegisterFlightRequest request) {

        return new RegisterFlightResponse(
                registerFlightUseCase.registerFlight(flightRestMapper.toCommand(request)).id());

    }

}
