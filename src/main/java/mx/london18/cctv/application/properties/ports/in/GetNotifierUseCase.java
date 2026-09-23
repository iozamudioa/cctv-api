package mx.london18.cctv.application.properties.ports.in;

import mx.london18.cctv.domain.model.configuration.Notifier;

public interface GetNotifierUseCase {

    Notifier findById(String id);

}
