package com.library.borrowing.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* com.library.borrowing.service..*(..))")
    public void serviceMethods() {
    }

    @Pointcut("@annotation(com.library.borrowing.aspects.LogExecutionTime)")
    public void timedMethods() {
    }

    @Around("serviceMethods() || timedMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long took = System.currentTimeMillis() - start;
            log.info("[{}] {} took {} ms", joinPoint.getSignature().getDeclaringType().getSimpleName(), method, took);
        }
    }
}
