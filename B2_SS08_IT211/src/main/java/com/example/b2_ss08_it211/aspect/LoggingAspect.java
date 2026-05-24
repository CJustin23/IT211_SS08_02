package com.example.b2_ss08_it211.aspect;

import com.example.b2_ss08_it211.entity.ErrorLog;
import com.example.b2_ss08_it211.repository.ErrorLogRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@Order(1)
public class LoggingAspect {

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @AfterThrowing(pointcut = "execution(* com.example.b2_ss08_it211.service.BookingService.*(..))", throwing = "ex")
    public void logServiceFailure(JoinPoint joinPoint, Throwable ex) {
        ErrorLog errorLog = new ErrorLog();
        errorLog.setTimestamp(LocalDateTime.now());
        errorLog.setMethodName(joinPoint.getSignature().getName());
        errorLog.setExceptionMessage(ex.getMessage() != null ? ex.getMessage() : ex.toString());
        errorLogRepository.save(errorLog);
    }
}
