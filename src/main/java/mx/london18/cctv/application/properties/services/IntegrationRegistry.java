package mx.london18.cctv.application.properties.services;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.properties.ports.in.ReloadIntegrationsUseCase;
import mx.london18.cctv.application.properties.ports.out.IntegrationRepositoryPort;
import mx.london18.cctv.domain.model.configuration.Integration;

@Service
@RequiredArgsConstructor
@Slf4j
public class IntegrationRegistry implements ReloadIntegrationsUseCase {

    private final IntegrationRepositoryPort integrationRepositoryPort;
    private volatile Map<String, Integration> integrationsById = Map.of();

    @Override
    public void reload() {
        List<Integration> integrations = integrationRepositoryPort.findAll();

        Map<String, Integration> newSnapshot = integrations.stream()
                .collect(Collectors.toMap(Integration::id, Function.identity()));

        integrationsById = Map.copyOf(newSnapshot);

        log.info("✅ Reloaded {} integrations:: {}", integrations.size(), integrationsById);
    }

    public Integration findById(String id) {
        return integrationsById.get(id);
    }
}
