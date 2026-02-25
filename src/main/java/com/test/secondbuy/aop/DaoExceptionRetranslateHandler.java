package com.test.secondbuy.aop;


import com.test.secondbuy.exception.DataConflictException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DaoExceptionRetranslateHandler {

    @Around("execution(* com.test.secondbuy.service.*Service.*(..))")
    public Object handleRepositoryException(ProceedingJoinPoint pjp) throws Throwable {
        try {
            return pjp.proceed();
        } catch (DataIntegrityViolationException ex) {
            log.error("Database error in {}.{}: {}",
                    pjp.getSignature().getDeclaringTypeName(),
                    pjp.getSignature().getName(),
                    ex.getMessage()
            );
            throw new DataConflictException("Conflict occurred on the server", ex);
        }
    }
}

