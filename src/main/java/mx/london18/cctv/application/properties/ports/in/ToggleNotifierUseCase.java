package mx.london18.cctv.application.properties.ports.in;

import mx.london18.cctv.domain.model.properties.ChannelNotifier;

public interface ToggleNotifierUseCase {

    ChannelNotifier setEnabled(String id, Boolean enabled);

}
