package mx.london18.cctv.adapters.in.rest.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.in.rest.mapper.ChannelNotifierMapper;
import mx.london18.cctv.adapters.in.rest.request.SaveChannelNotifierRequest;
import mx.london18.cctv.adapters.in.rest.request.ToggleChannelNotifierRequest;
import mx.london18.cctv.adapters.in.rest.response.ChannelNotifierResponse;
import mx.london18.cctv.application.properties.ports.in.GetNotifierUseCase;
import mx.london18.cctv.application.properties.ports.in.GetNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.in.SaveNotifierUseCase;
import mx.london18.cctv.application.properties.ports.in.ToggleNotifierUseCase;



@RestController
@RequestMapping("/api/notifiers")
@RequiredArgsConstructor
public class ChannelNotifierController {

    private final GetNotifierUseCase getNotifierUseCase;
    private final GetNotifiersUseCase getNotifiersUseCase;
    private final SaveNotifierUseCase saveNotifierUseCase;
    private final ToggleNotifierUseCase toggleNotifierUseCase;

    private final ChannelNotifierMapper channelNotifierMapper;

    @GetMapping
    public List<ChannelNotifierResponse> getNotifiers() {
        return getNotifiersUseCase.findAll().stream().map(channelNotifierMapper::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ChannelNotifierResponse getNotifier(@PathVariable String id) {
        return channelNotifierMapper.toResponse(getNotifierUseCase.findById(id));
    }

    @PutMapping("/{id}")
    public ChannelNotifierResponse save(@PathVariable String id,
            @Valid @RequestBody SaveChannelNotifierRequest request) {
        return channelNotifierMapper
                .toResponse(saveNotifierUseCase.save(channelNotifierMapper.toCommand(id, request)));
    }

    @PatchMapping("/{id}/enabled")
    public ChannelNotifierResponse toggleEnabled(@PathVariable String id,
            @Valid @RequestBody ToggleChannelNotifierRequest request) {
        return channelNotifierMapper
                .toResponse(toggleNotifierUseCase.setEnabled(id, request.enabled()));
    }



}
