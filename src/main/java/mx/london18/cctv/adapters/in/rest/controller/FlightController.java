package mx.london18.cctv.adapters.in.rest.controller;

import java.time.LocalDate;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.in.rest.mapper.FlightRestMapper;
import mx.london18.cctv.adapters.in.rest.request.RegisterFlightRequest;
import mx.london18.cctv.adapters.in.rest.response.FlightEventResponse;
import mx.london18.cctv.adapters.in.rest.response.PagedResponse;
import mx.london18.cctv.adapters.in.rest.response.RegisterFlightResponse;
import mx.london18.cctv.adapters.in.rest.support.PaginationResolver;
import mx.london18.cctv.application.flight.ports.in.GetFlightEventsUseCase;
import mx.london18.cctv.application.flight.ports.in.GetLatestFlightUseCase;
import mx.london18.cctv.application.flight.ports.in.RegisterFlightUseCase;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Flight;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Slf4j
public class FlightController {

        private final FlightRestMapper flightRestMapper;
        private final RegisterFlightUseCase registerFlightUseCase;
        private final GetLatestFlightUseCase getLatestFlightService;
        private final GetFlightEventsUseCase getFlightEventsUseCase;
        private final PaginationResolver paginationResolver;
        private final ObjectMapper objectMapper;

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public RegisterFlightResponse registerFlight(@RequestBody RegisterFlightRequest request) {
                return new RegisterFlightResponse(registerFlightUseCase
                                .registerFlight(flightRestMapper.toCommand(request)).id());

        }

        @PostMapping("/debug")
        public void register(@RequestBody Map<String, Object> payload) {
                log.info("{}", objectMapper.writeValueAsString(payload));
        }

        @GetMapping
        public ResponseEntity<PagedResponse<FlightEventResponse>> getCameraEvents(
                        @RequestParam(required = false) @DateTimeFormat(
                                        iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        @RequestParam(required = false) Integer page,
                        @RequestParam(required = false) Integer size) {

                PageResult<Flight> flightEvents = getFlightEventsUseCase.getFlightEvents(date,
                                paginationResolver.page(page), paginationResolver.size(size));

                return new ResponseEntity<>(new PagedResponse<>(
                                flightEvents.content().stream().map(flightRestMapper::toResponse)
                                                .toList(),
                                flightEvents.totalElements(), flightEvents.totalPages(),
                                flightEvents.page(), flightEvents.size(), flightEvents.first(),
                                flightEvents.last(), flightEvents.hasNext(),
                                flightEvents.hasPrevious()), HttpStatus.OK);

        }

        @GetMapping("/latest")
        public FlightEventResponse getLatestFlight() {
                Flight latestFlight = getLatestFlightService.getLatest();
                return flightRestMapper.toResponse(latestFlight);
        }

}
