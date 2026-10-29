package mx.london18.cctv.application.properties.services;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.properties.ports.in.ReloadNotifiersUseCase;
import mx.london18.cctv.application.properties.ports.out.NotifierRepositoryPort;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotifierRegistry implements ReloadNotifiersUseCase {

    private final NotifierRepositoryPort notifierRepositoryPort;

    private volatile Map<String, List<Notifier>> notifiersByType = Map.of();

    @Override
    public void reload() {

        List<Notifier> notifiers = notifierRepositoryPort.findAll();

        Map<String, List<Notifier>> newSnapshot = notifiers.stream()
                .collect(Collectors.groupingBy(Notifier::notificationType));

        notifiersByType = Map.copyOf(newSnapshot);

        log.info("✅ Reloaded {} notifiers:: {}", notifiers.size(), notifiersByType);
    }

    public List<Notifier> findByNotificationType(String type) {

        return notifiersByType.getOrDefault(type, List.of());
    }
}
