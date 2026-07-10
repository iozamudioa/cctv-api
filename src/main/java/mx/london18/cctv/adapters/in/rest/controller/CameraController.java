package mx.london18.cctv.adapters.in.rest.controller;

import java.time.LocalDate;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.in.rest.request.CreateCameraRequest;
import mx.london18.cctv.adapters.in.rest.response.CreateCameraResponse;
import mx.london18.cctv.adapters.in.rest.response.ImageEventResponse;
import mx.london18.cctv.adapters.in.rest.response.PagedResponse;
import mx.london18.cctv.adapters.in.rest.support.PaginationResolver;
import mx.london18.cctv.application.camera.commands.CreateCameraCommand;
import mx.london18.cctv.application.camera.ports.in.CreateCameraUseCase;
import mx.london18.cctv.application.image.ports.in.GetCameraEventsUseCase;
import mx.london18.cctv.application.image.ports.in.GetLatestImageUseCase;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.config.CctvProperties;
import mx.london18.cctv.domain.model.Camera;
import mx.london18.cctv.domain.model.Image;


@RestController
@RequestMapping("/api/cameras")
@RequiredArgsConstructor
public class CameraController {

        private final CreateCameraUseCase createCameraUseCase;
        private final GetLatestImageUseCase getLatestImageUseCase;
        private final GetCameraEventsUseCase getCameraEventsUseCase;
        private final CctvProperties cctvProperties;
        private final PaginationResolver paginationResolver;

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public CreateCameraResponse createCamera(@Valid @RequestBody CreateCameraRequest request) {
                Camera camera = createCameraUseCase
                                .create(new CreateCameraCommand(request.code(), request.name()));
                return new CreateCameraResponse(camera.id());
        }

        @GetMapping("/{cameraCode}/events")
        public ResponseEntity<PagedResponse<ImageEventResponse>> getCameraEvents(
                        @PathVariable String cameraCode,
                        @RequestParam(required = false) @DateTimeFormat(
                                        iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        @RequestParam(required = false) Integer page,
                        @RequestParam(required = false) Integer size) {

                PageResult<Image> result = getCameraEventsUseCase.getCameraEvents(cameraCode, date,
                                paginationResolver.page(page), paginationResolver.size(size));

                return ResponseEntity.ok(new PagedResponse<>(
                                result.content().stream().map(image -> new ImageEventResponse(
                                                image.id(), image.createdAt(),
                                                "%s/api/images/%s".formatted(
                                                                cctvProperties.getPublicUrl(),
                                                                image.id())))
                                                .toList(),
                                result.totalElements(), result.totalPages(), result.page(),
                                result.size(), result.first(), result.last(), result.hasNext(),
                                result.hasPrevious()));
        }

        @GetMapping("/{cameraCode}/latest")
        public ResponseEntity<Resource> getLatestImage(@PathVariable String cameraCode) {

                Resource image = getLatestImageUseCase.getLatest(cameraCode);

                return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                                .cacheControl(CacheControl.noCache())
                                .header(HttpHeaders.CONTENT_DISPOSITION, "inline").body(image);
        }

}
