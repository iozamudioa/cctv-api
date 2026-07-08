package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.constraints.NotBlank;

public record CreateCameraRequest(@NotBlank(message = "Camera code is required") String code,
        @NotBlank(message = "Camera name is required") String name) {

}
