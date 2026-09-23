package mx.london18.cctv.application.properties.ports.in;

import mx.london18.cctv.application.properties.commands.SaveNotifierCommand;
import mx.london18.cctv.domain.model.configuration.Notifier;

public interface SaveNotifierUseCase {

    Notifier save(SaveNotifierCommand command);

}
