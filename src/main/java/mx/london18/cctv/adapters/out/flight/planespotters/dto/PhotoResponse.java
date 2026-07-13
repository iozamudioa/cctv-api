package mx.london18.cctv.adapters.out.flight.planespotters.dto;

import java.util.List;

public record PhotoResponse(List<Photo> photos, String error) {

}
