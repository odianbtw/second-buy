package com.test.secondbuy.aop;


import com.test.secondbuy.exception.DataConflictException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ServiceExceptionHandler {

    @AfterThrowing(
            pointcut = "execution(* com.test.secondbuy.service.*Service.*(..))",
            throwing = "ex"
    )
    public void handleRepositoryException(JoinPoint joinPoint, Exception ex) throws Exception {
        log.error("Database error in {}.{}: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                ex.getMessage()
        );

        if (ex instanceof DataIntegrityViolationException) {
            throw new DataConflictException("Database operation failed", ex);
        }

        throw ex;
    }
}
