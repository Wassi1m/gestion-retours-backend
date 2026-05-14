package com.gestion.retours.aspect;

import com.gestion.retours.annotation.LoggedApi;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * « Middleware » : mesure le temps des endpoints des contrôleurs marqués {@link LoggedApi}.
 */
@Aspect
@Component
@Order(0)
public class RestControllerLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(RestControllerLoggingAspect.class);

    @Around("@within(loggedApi) && within(com.gestion.retours.controller..*) && execution(public * *(..))")
    public Object logAround(ProceedingJoinPoint pjp, LoggedApi loggedApi) throws Throwable {
        String tag = StringUtils.hasText(loggedApi.value()) ? loggedApi.value() : pjp.getSignature().getDeclaringType().getSimpleName();
        String method = pjp.getSignature().getName();
        long t0 = System.nanoTime();
        try {
            Object out = pjp.proceed();
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            if (ms > 500) {
                log.warn("[API {}] {} terminé en {} ms (lent)", tag, method, ms);
            } else {
                log.debug("[API {}] {} en {} ms", tag, method, ms);
            }
            return out;
        } catch (Throwable ex) {
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            log.warn("[API {}] {} échoué après {} ms : {}", tag, method, ms, ex.getMessage());
            throw ex;
        }
    }
}
