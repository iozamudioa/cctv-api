package mx.london18.cctv.application.properties.ports.out;

import java.util.List;
import java.util.Optional;
import mx.london18.cctv.domain.model.configuration.Integration;

public interface IntegrationRepositoryPort {

    List<Integration> findAll();

    Optional<Integration> findById(String id);

}
