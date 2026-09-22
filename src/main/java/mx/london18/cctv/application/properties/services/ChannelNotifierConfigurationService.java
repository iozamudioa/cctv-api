package mx.london18.cctv.application.properties.services;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.application.notification.ports.out.NotificationExpressionValidator;
import mx.london18.cctv.application.properties.commands.SaveChannelNotifierCommand;
import mx.london18.cctv.application.properties.ports.in.GetNotifierUseCase;
import mx.london18.cctv.application.properties.ports.in.GetNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.in.ReloadChannelNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.in.SaveNotifierUseCase;
import mx.london18.cctv.application.properties.ports.in.ToggleNotifierUseCase;
import mx.london18.cctv.application.properties.ports.out.ChannelNotifierRepositoryPort;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

@Service
@RequiredArgsConstructor
public class ChannelNotifierConfigurationService implements SaveNotifierUseCase, GetNotifierUseCase,
        ToggleNotifierUseCase, GetNotifiersUseCase {

    private final ChannelNotifierRepositoryPort notifierRepositoryPort;

    private final ReloadChannelNotifiersUseCase reloadNotifiersUseCase;

    private final NotificationExpressionValidator expressionValidator;

    @Override
    public List<ChannelNotifier> findAll() {
        return notifierRepositoryPort.findAll();
    }

    @Override
    public ChannelNotifier setEnabled(String id, Boolean enabled) {
        ChannelNotifier current = findById(id);

        ChannelNotifier updated =
                new ChannelNotifier(current.id(), current.notificationType(), current.channel(),
                        enabled, current.schedule(), current.configuration(), current.payload());

        ChannelNotifier saved = notifierRepositoryPort.save(updated);

        reloadNotifiersUseCase.reload();

        return saved;
    }

    @Override
    public ChannelNotifier findById(String id) {
        return notifierRepositoryPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notifier not found"));
    }

    @Override
    public ChannelNotifier save(SaveChannelNotifierCommand command) {

        expressionValidator.validate(command.notificationType(), command.payload());

        ChannelNotifier notifier = new ChannelNotifier(command.id(), command.notificationType(),
                command.channel(), command.enabled(), command.schedule(), command.configuration(),
                command.payload());
        ChannelNotifier saved = notifierRepositoryPort.save(notifier);

        reloadNotifiersUseCase.reload();

        return saved;
    }

}
