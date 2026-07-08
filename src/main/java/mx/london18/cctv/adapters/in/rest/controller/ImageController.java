package mx.london18.cctv.adapters.in.rest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.in.rest.request.SaveImageRequest;
import mx.london18.cctv.adapters.in.rest.response.SaveImageResponse;
import mx.london18.cctv.application.image.commands.SaveImageCommand;
import mx.london18.cctv.application.image.ports.in.SaveImageUseCase;
import mx.london18.cctv.domain.model.Image;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/images")
@Slf4j
public class ImageController {

    private final SaveImageUseCase saveImageUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaveImageResponse save(@Valid @RequestBody SaveImageRequest request) {

        log.info("Received image {}:", request);

        Image image = saveImageUseCase
                .save(new SaveImageCommand(request.cameraCode(), request.absolutePath()));

        return new SaveImageResponse(image.id());
    }
}
