package mx.london18.cctv.adapters.in.rest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.presence.commands.CreatePresenceCommand;
import mx.london18.cctv.application.presence.ports.in.CreatePresenceUseCase;
import mx.london18.cctv.application.presence.view.PresenceView;

@RestController
@RequestMapping("/api/presence")
@RequiredArgsConstructor
public class PresenceController {

    private final CreatePresenceUseCase createPresenceUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PresenceView createPresence(@RequestBody CreatePresenceCommand command) {
        return createPresenceUseCase.createPresence(command);
    }
}
