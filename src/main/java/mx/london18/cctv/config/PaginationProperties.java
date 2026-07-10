package mx.london18.cctv.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "pagination")
@Getter
@Setter
public class PaginationProperties {

    private int defaultPageSize;
    private int defaultPageNumber;
}
