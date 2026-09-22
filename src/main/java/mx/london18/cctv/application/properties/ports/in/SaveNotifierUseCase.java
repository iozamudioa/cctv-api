package mx.london18.cctv.application.properties.ports.in;

import mx.london18.cctv.application.properties.commands.SaveChannelNotifierCommand;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

public interface SaveNotifierUseCase {

    ChannelNotifier save(SaveChannelNotifierCommand command);

}
