package com.example.session8_ex2.aspect;

import com.example.session8_ex2.entity.ErrorLog;
import com.example.session8_ex2.repository.ErrorLogRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@Order(1)
public class TicketServiceLoggingAspect {

    private final ErrorLogRepository errorLogRepository;

    public TicketServiceLoggingAspect(ErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    @AfterThrowing(
            pointcut = "execution(* com.example.session8_ex2.service..*(..))",
            throwing = "exception"
    )
    public void logFailure(JoinPoint joinPoint, Exception exception) {
        ErrorLog errorLog = new ErrorLog(
                LocalDateTime.now(),
                joinPoint.getSignature().toShortString(),
                exception.getMessage()
        );

        try {
            errorLogRepository.save(errorLog);
        } catch (Exception ignored) {
            // Keep original service exception untouched.
        }
    }
}
