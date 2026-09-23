package mx.london18.cctv.application.properties.services;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.ports.out.NotificationExpressionValidator;
import mx.london18.cctv.application.properties.commands.SaveNotifierCommand;
import mx.london18.cctv.application.properties.ports.in.GetNotifierUseCase;
import mx.london18.cctv.application.properties.ports.in.GetNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.in.ReloadNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.in.SaveNotifierUseCase;
import mx.london18.cctv.application.properties.ports.in.ToggleNotifierUseCase;
import mx.london18.cctv.application.properties.ports.out.NotifierRepositoryPort;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Service
@RequiredArgsConstructor
public class NotifierConfigurationService implements SaveNotifierUseCase, GetNotifierUseCase,
        ToggleNotifierUseCase, GetNotifiersUseCase {

    private final NotifierRepositoryPort notifierRepositoryPort;

    private final ReloadNotifiersUseCase reloadNotifiersUseCase;

    private final NotificationExpressionValidator expressionValidator;

    @Override
    public List<Notifier> findAll() {
        return notifierRepositoryPort.findAll();
    }

    @Override
    public Notifier setEnabled(String id, Boolean enabled) {
        Notifier current = findById(id);

        Notifier updated = new Notifier(current.id(), current.notificationType(), enabled,
                current.schedule(), current.integrationId(), current.deliveryTemplate());

        Notifier saved = notifierRepositoryPort.save(updated);

        reloadNotifiersUseCase.reload();

        return saved;
    }

    @Override
    public Notifier findById(String id) {
        return notifierRepositoryPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notifier not found"));
    }

    @Override
    public Notifier save(SaveNotifierCommand command) {

        expressionValidator.validate(command.notificationType(),
                command.deliveryTemplate().payload());

        Notifier notifier =
                new Notifier(command.id(), command.notificationType(), command.enabled(),
                        command.schedule(), command.integrationId(), command.deliveryTemplate());
        Notifier saved = notifierRepositoryPort.save(notifier);

        reloadNotifiersUseCase.reload();

        return saved;
    }

}
