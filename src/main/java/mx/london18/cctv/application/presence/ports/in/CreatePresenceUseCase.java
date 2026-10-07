package mx.london18.cctv.application.presence.ports.in;

import mx.london18.cctv.application.presence.commands.CreatePresenceCommand;
import mx.london18.cctv.application.presence.view.PresenceView;

public interface CreatePresenceUseCase {

    PresenceView createPresence(CreatePresenceCommand command);

}
