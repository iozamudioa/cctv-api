package mx.london18.cctv.adapters.out.notification;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.properties.ports.in.ReloadChannelNotifiersUseCase;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChannelNotifierReloadScheduler {

    private final ReloadChannelNotifiersUseCase reloadNotifiersUseCase;

    @EventListener(ApplicationReadyEvent.class)
    public void loadOnStartup() {

        log.info("Loading notification notifiers...");

        reloadNotifiersUseCase.reload();
    }

    @Scheduled(fixedDelayString = "${notifications.reload-interval-ms:60000}")
    public void reload() {

        log.debug("Reloading notification notifiers...");

        reloadNotifiersUseCase.reload();
    }

}
