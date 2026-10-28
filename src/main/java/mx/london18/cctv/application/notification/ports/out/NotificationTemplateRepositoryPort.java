package mx.london18.cctv.application.notification.ports.out;

import java.util.Optional;
import mx.london18.cctv.domain.model.configuration.NotificationTemplate;

public interface NotificationTemplateRepositoryPort {

    Optional<NotificationTemplate> findById(String id);
}
