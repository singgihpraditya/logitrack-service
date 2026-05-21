package com.example.logitrack.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * AOP Aspect untuk logging otomatis semua method di layer controller.
 * Log mencatat: nama method, argumen (jika ada), durasi eksekusi, dan hasil.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    /**
     * Intercept semua method di semua class dalam package controller.
     */
    @Around("execution(* com.example.logitrack.controller..*(..))")
    public Object logControllerExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className  = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();

        log.info("→ [{}] {}", className, methodName);

        long startTime = System.currentTimeMillis();
        Object result;

        try {
            result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.info("← [{}] {} selesai dalam {}ms", className, methodName, duration);
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("✗ [{}] {} gagal dalam {}ms — {}: {}",
                    className, methodName, duration,
                    ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }

        return result;
    }

    /**
     * Log semua method di layer service (level DEBUG).
     */
    @Around("execution(* com.example.logitrack.service..*(..))")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getDeclaringType().getSimpleName() + "." + signature.getName();

        log.debug("→ Service: {}", methodName);

        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - startTime;

        log.debug("← Service: {} ({}ms)", methodName, duration);
        return result;
    }
}
