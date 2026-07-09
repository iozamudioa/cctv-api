package mx.london18.cctv.application.shared;

import java.util.List;

public record PageResult<T>(List<T> content, long totalElements, int totalPages, int page, int size,
        boolean first, boolean last, boolean hasNext, boolean hasPrevious) {

}
