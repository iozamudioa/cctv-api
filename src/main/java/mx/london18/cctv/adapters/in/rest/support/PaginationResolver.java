package mx.london18.cctv.adapters.in.rest.support;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.config.PaginationProperties;

@Component
@RequiredArgsConstructor
public class PaginationResolver {

    private final PaginationProperties properties;

    public int page(Integer page) {
        return page == null || page < 0 ? properties.getDefaultPageNumber() : page;
    }

    public int size(Integer size) {
        return size == null || size <= 0 ? properties.getDefaultPageSize() : size;
    }

}
