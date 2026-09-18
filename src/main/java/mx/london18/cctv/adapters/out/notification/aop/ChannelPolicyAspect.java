package mx.london18.cctv.adapters.out.notification.aop;

import java.util.List;
import java.util.Map;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.notification.policy.ChannelPolicy;
import mx.london18.cctv.application.notification.model.Notification;


@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class ChannelPolicyAspect {

    private final List<ChannelPolicy> policies;

    @PostConstruct
    void init() {
        log.info("✅ ChannelPolicyAspect loaded with {} policies", policies.size());

        policies.forEach(policy -> log.info("   └── {}", policy.getClass().getSimpleName()));
    }

    @Around("""
            execution(* mx.london18.cctv.adapters.out.notification.ChannelAdapter+.publish(..))
            && args(channelName, notification, configuration)
            """)
    public Object applyPolicies(ProceedingJoinPoint joinPoint, String channelName,
            Notification notification, Map<String, Object> configuration) throws Throwable {

        for (ChannelPolicy policy : policies) {

            if (!policy.supports(configuration)) {
                continue;
            }

            if (!policy.allow(channelName, notification, configuration)) {

                log.debug("Channel '{}' blocked by policy {}", channelName,
                        policy.getClass().getSimpleName());

                return null;
            }
        }

        return joinPoint.proceed();
    }

}
