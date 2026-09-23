package mx.london18.cctv.application.properties.ports.in;

import java.util.List;
import mx.london18.cctv.domain.model.configuration.Notifier;

public interface GetNotifiersUseCase {

    List<Notifier> findAll();

}
