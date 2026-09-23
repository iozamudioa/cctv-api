package mx.london18.cctv.adapters.out.notification.aop;

import java.util.List;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.policy.NotificationPolicy;
import mx.london18.cctv.application.notification.model.Notification;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationPolicyAspect {

    private final List<NotificationPolicy> policies;

    @PostConstruct
    void init() {

        log.info("NotificationPolicyAspect loaded with {} policies", policies.size());

        policies.forEach(policy -> log.info("   └── {}", policy.getClass().getSimpleName()));
    }

    @Around("""
            @annotation(mx.london18.cctv.adapters.out.notification.aop.ApplyNotificationPolicies)
            && args(notifier, notification)
            """)
    public Object applyPolicies(ProceedingJoinPoint joinPoint, Notifier notifier,
            Notification notification) throws Throwable {

        for (NotificationPolicy policy : policies) {

            if (!policy.supports(notifier)) {
                continue;
            }

            if (!policy.allow(notification, notifier)) {

                log.info("Notifier '{}' blocked by policy {}", notifier.id(),
                        policy.getClass().getSimpleName());

                return null;
            }
        }

        return joinPoint.proceed();
    }
}
