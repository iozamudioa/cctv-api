package mx.london18.cctv.adapters.out.notification.engine.validation;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.annotation.NotificationType;
import mx.london18.cctv.application.notification.model.NotificationEvent;

@Component
@Slf4j
public class NotificationEventTypeRegistry {

    private final Map<String, Class<? extends NotificationEvent>> eventTypes;

    public NotificationEventTypeRegistry() {

        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);

        scanner.addIncludeFilter(new AnnotationTypeFilter(NotificationType.class));

        this.eventTypes = scanner.findCandidateComponents("mx.london18.cctv").stream()
                .map(bean -> resolve(bean.getBeanClassName()))
                .collect(Collectors.toUnmodifiableMap(
                        clazz -> clazz.getAnnotation(NotificationType.class).value(),
                        Function.identity()));

        eventTypes.forEach((type, clazz) -> log.info("✅ NotificationType registered: '{}' -> {}",
                type, clazz.getSimpleName()));

        log.info("✅ NotificationEventTypeRegistry loaded with {} notification types",
                eventTypes.size());
    }

    private Class<? extends NotificationEvent> resolve(String className) {

        Class<?> clazz = ClassUtils.resolveClassName(className, getClass().getClassLoader());

        return clazz.asSubclass(NotificationEvent.class);
    }

    public Class<? extends NotificationEvent> get(String type) {

        Class<? extends NotificationEvent> eventType = eventTypes.get(type);

        if (eventType == null) {
            throw new IllegalArgumentException("Unknown notification type: " + type);
        }

        return eventType;
    }
}
