package mx.london18.cctv.application.presence.event;

import mx.london18.cctv.application.notification.annotation.NotificationType;
import mx.london18.cctv.application.notification.model.NotificationEvent;
import mx.london18.cctv.application.presence.view.PresenceView;

@NotificationType("presence-radar-enter")
public record PresenceRadarEnterEvent(PresenceView presence) implements NotificationEvent {

}
