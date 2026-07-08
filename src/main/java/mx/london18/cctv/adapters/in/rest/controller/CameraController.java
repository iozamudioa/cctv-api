package mx.london18.cctv.adapters.in.rest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.in.rest.request.CreateCameraRequest;
import mx.london18.cctv.adapters.in.rest.response.CreateCameraResponse;
import mx.london18.cctv.application.camera.commands.CreateCameraCommand;
import mx.london18.cctv.application.camera.ports.in.CreateCameraUseCase;
import mx.london18.cctv.domain.model.Camera;


@RestController
@RequestMapping("/api/cameras")
@RequiredArgsConstructor
public class CameraController {

    private final CreateCameraUseCase createCameraUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateCameraResponse createCamera(@Valid @RequestBody CreateCameraRequest request) {
        Camera camera =
                createCameraUseCase.create(new CreateCameraCommand(request.code(), request.name()));
        return new CreateCameraResponse(camera.id());
    }

}
