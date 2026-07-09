package mx.london18.cctv.adapters.in.rest.response;

import java.util.List;

public record PagedResponse<T>(List<T> content, long totalElements, int totalPages, int page,
        int size, boolean first, boolean last, boolean hasNext, boolean hasPrevious) {

}
