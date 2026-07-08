package mx.london18.cctv.adapters.in.rest.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.in.rest.request.SaveImageRequest;
import mx.london18.cctv.adapters.in.rest.response.SaveImageResponse;
import mx.london18.cctv.application.image.commands.SaveImageCommand;
import mx.london18.cctv.application.image.ports.in.GetImageUseCase;
import mx.london18.cctv.application.image.ports.in.GetLatestImageUseCase;
import mx.london18.cctv.application.image.ports.in.SaveImageUseCase;
import mx.london18.cctv.domain.model.Image;


@RequiredArgsConstructor
@RestController
@Slf4j
public class ImageController {

    private final SaveImageUseCase saveImageUseCase;
    private final GetImageUseCase getImageUseCase;
    private final GetLatestImageUseCase getLatestImageUseCase;

    @PostMapping("/api/images")
    @ResponseStatus(HttpStatus.CREATED)
    public SaveImageResponse save(@Valid @RequestBody SaveImageRequest request) {

        log.info("Received image {}:", request);

        Image image = saveImageUseCase
                .save(new SaveImageCommand(request.cameraCode(), request.absolutePath()));

        return new SaveImageResponse(image.id());
    }

    @GetMapping("/api/images/{imageId}")
    public ResponseEntity<Resource> getImage(@PathVariable String imageId) {

        Resource image = getImageUseCase.getById(imageId);

        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.noCache())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline").body(image);
    }

    @GetMapping("/api/cameras/{cameraCode}/latest")
    public ResponseEntity<Resource> getLatestImage(@PathVariable String cameraCode) {

        Resource image = getLatestImageUseCase.getLatest(cameraCode);

        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.noCache())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline").body(image);
    }
}
