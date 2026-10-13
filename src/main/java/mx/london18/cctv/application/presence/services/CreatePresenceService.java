package mx.london18.cctv.application.presence.services;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.application.notification.model.NotificationEvent;
import mx.london18.cctv.application.notification.ports.out.NotificationPublisher;
import mx.london18.cctv.application.presence.commands.CreatePresenceCommand;
import mx.london18.cctv.application.presence.event.PresenceRadarEnterEvent;
import mx.london18.cctv.application.presence.event.PresenceRadarExitEvent;
import mx.london18.cctv.application.presence.event.PresenceWifiConnectedEvent;
import mx.london18.cctv.application.presence.event.PresenceWifiDisconnectedEvent;
import mx.london18.cctv.application.presence.ports.in.CreatePresenceUseCase;
import mx.london18.cctv.application.presence.ports.out.PresenceRepositoryPort;
import mx.london18.cctv.application.presence.view.PresenceView;
import mx.london18.cctv.domain.model.presence.Presence;
import mx.london18.cctv.domain.model.presence.PresenceType;

@Service
@RequiredArgsConstructor
public class CreatePresenceService implements CreatePresenceUseCase {

    private final PresenceRepositoryPort presenceRepositoryPort;
    private final NotificationPublisher notificationPublisher;

    @Override
    public PresenceView createPresence(CreatePresenceCommand command) {

        PresenceType presenceType = PresenceType.fromDescription(command.type());

        LocalDateTime now = LocalDateTime.now();

        Duration duration = null;

        PresenceType previousType = switch (presenceType) {
            case RADAR_ENTER -> PresenceType.RADAR_EXIT;
            case RADAR_EXIT -> PresenceType.RADAR_ENTER;
            case WIFI_CONNECTED -> PresenceType.WIFI_DISCONNECTED;
            case WIFI_DISCONNECTED -> PresenceType.WIFI_CONNECTED;
            default -> throw new IllegalArgumentException("Unexpected value: " + presenceType);
        };

        duration = presenceRepositoryPort
                .findLatestByPersonAndTypeAndZone(command.person(), previousType, command.zone())
                .map(previous -> Duration.between(previous.occurredAt(), now)).orElse(null);

        Presence savedPresence = presenceRepositoryPort.save(new Presence(command.person(),
                command.source(), presenceType, now, command.zone()));

        PresenceView presenceView = new PresenceView(savedPresence, duration);

        NotificationEvent notificationEvent = switch (presenceType) {
            case RADAR_ENTER -> new PresenceRadarEnterEvent(presenceView);
            case RADAR_EXIT -> new PresenceRadarExitEvent(presenceView);
            case WIFI_CONNECTED -> new PresenceWifiConnectedEvent(presenceView);
            case WIFI_DISCONNECTED -> new PresenceWifiDisconnectedEvent(presenceView);
            default -> null;
        };

        if (notificationEvent != null) {
            notificationPublisher.publish(new Notification(notificationEvent));
        }

        return presenceView;
    }



}


