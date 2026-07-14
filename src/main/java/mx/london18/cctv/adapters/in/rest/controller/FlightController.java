package mx.london18.cctv.adapters.in.rest.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.in.rest.mapper.FlightRestMapper;
import mx.london18.cctv.adapters.in.rest.request.RegisterFlightRequest;
import mx.london18.cctv.adapters.in.rest.response.PagedResponse;
import mx.london18.cctv.adapters.in.rest.response.RegisterFlightResponse;
import mx.london18.cctv.adapters.in.rest.support.PaginationResolver;
import mx.london18.cctv.application.flight.ports.in.GetFlightEventsUseCase;
import mx.london18.cctv.application.flight.ports.in.GetLatestFlightUseCase;
import mx.london18.cctv.application.flight.ports.in.RegisterFlightUseCase;
import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.application.shared.PageResult;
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

        @PostMapping("/{provider}")
        @ResponseStatus(HttpStatus.CREATED)
        public RegisterFlightResponse registerFlight(@PathVariable String provider,
                        @RequestBody RegisterFlightRequest request) {
                return new RegisterFlightResponse(registerFlightUseCase
                                .registerFlight(flightRestMapper.toCommand(provider, request))
                                .id());

        }

        @PostMapping("/{provider}/batch")
        @ResponseStatus(HttpStatus.CREATED)
        public List<RegisterFlightResponse> registerFlight(@PathVariable String provider,
                        @RequestBody @NotEmpty List<RegisterFlightRequest> requests) {


                log.info("Registrando {} vuelos.", requests.size());
                List<RegisterFlightResponse> responses = requests.stream()
                                .map(request -> new RegisterFlightResponse(registerFlightUseCase
                                                .registerFlight(flightRestMapper.toCommand(provider,
                                                                request))
                                                .id()))
                                .toList();

                return responses;

        }

        @PostMapping("/{provider}/debug")
        public void register(@PathVariable String provider, @RequestBody Object payload) {

                if (payload instanceof List<?> list) {
                        log.info("debug: size: {} content: {}", list.size(),
                                        objectMapper.writeValueAsString(list));
                } else {
                        log.info("debug: content: {}", objectMapper.writeValueAsString(payload));
                }
        }

        @GetMapping
        public ResponseEntity<PagedResponse<FlightView>> getFlightEvents(
                        @RequestParam(required = false) @DateTimeFormat(
                                        iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        @RequestParam(required = false) Integer page,
                        @RequestParam(required = false) Integer size) {

                PageResult<FlightView> flightEvents = getFlightEventsUseCase.getFlightEvents(date,
                                paginationResolver.page(page), paginationResolver.size(size));

                return ResponseEntity.ok(new PagedResponse<>(flightEvents.content(),
                                flightEvents.totalElements(), flightEvents.totalPages(),
                                flightEvents.page(), flightEvents.size(), flightEvents.first(),
                                flightEvents.last(), flightEvents.hasNext(),
                                flightEvents.hasPrevious()));
        }

        @GetMapping("/latest")
        public FlightView getLatestFlight() {
                return getLatestFlightService.getLatest();
        }

}
