package com.library.borrowing.aspects;

import com.library.borrowing.common.UserContext;
import java.util.Arrays;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {

    private static final Logger audit = LoggerFactory.getLogger("AUDIT");

    @Pointcut("execution(* com.library.borrowing.controller..*(..))")
    public void controllerMethods() {
    }

    @AfterReturning(pointcut = "controllerMethods()", returning = "result")
    public void auditCall(JoinPoint joinPoint, Object result) {
        Long userId = UserContext.userId();
        String role = UserContext.role();
        audit.info("user={} role={} action={} args={}",
                userId == null ? "anonymous" : userId,
                role == null ? "-" : role,
                joinPoint.getSignature().toShortString(),
                Arrays.toString(joinPoint.getArgs()));
    }
}
