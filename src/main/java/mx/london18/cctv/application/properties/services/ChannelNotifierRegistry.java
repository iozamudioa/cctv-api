package mx.london18.cctv.application.properties.services;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.properties.ports.in.ReloadChannelNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.out.ChannelNotifierRepositoryPort;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChannelNotifierRegistry implements ReloadChannelNotifiersUseCase {

    private final ChannelNotifierRepositoryPort notifierRepositoryPort;

    private volatile Map<String, List<ChannelNotifier>> notifiersByType = Map.of();

    @Override
    public void reload() {

        List<ChannelNotifier> notifiers = notifierRepositoryPort.findAll();

        Map<String, List<ChannelNotifier>> newSnapshot = notifiers.stream()
                .collect(Collectors.groupingBy(ChannelNotifier::notificationType));

        notifiersByType = Map.copyOf(newSnapshot);

        log.info("✅ Reloaded {} notifiers", notifiers.size());
    }

    public List<ChannelNotifier> findByNotificationType(String type) {

        return notifiersByType.getOrDefault(type, List.of());
    }
}
