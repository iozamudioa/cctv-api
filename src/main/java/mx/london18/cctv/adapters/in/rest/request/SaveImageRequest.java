package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.constraints.NotBlank;

public record SaveImageRequest(@NotBlank(message = "Camera code is required") String cameraCode,
        @NotBlank(message = "Absolute path is required") String absolutePath) {

}
