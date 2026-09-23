package mx.london18.cctv.application.properties.ports.out;

import java.util.List;
import java.util.Optional;
import mx.london18.cctv.domain.model.configuration.Notifier;

public interface NotifierRepositoryPort {

    List<Notifier> findAll();

    Optional<Notifier> findById(String id);

    Notifier save(Notifier notifier);

}
