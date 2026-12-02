package com.library.borrowing.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ErrorAspect {

    private static final Logger log = LoggerFactory.getLogger(ErrorAspect.class);

    @Pointcut("execution(* com.library.borrowing.service..*(..))")
    public void serviceMethods() {
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logError(JoinPoint joinPoint, Exception ex) {
        log.warn("[{}] failed: {}", joinPoint.getSignature().toShortString(), ex.getMessage());
    }
}
