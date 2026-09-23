package mx.london18.cctv.application.properties.ports.in;

import mx.london18.cctv.domain.model.configuration.Notifier;

public interface ToggleNotifierUseCase {

    Notifier setEnabled(String id, Boolean enabled);

}
