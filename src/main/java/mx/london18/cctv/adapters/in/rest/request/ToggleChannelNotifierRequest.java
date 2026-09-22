package mx.london18.cctv.adapters.in.rest.request;

import jakarta.validation.constraints.NotNull;

public record ToggleChannelNotifierRequest(@NotNull Boolean enabled) {

}
