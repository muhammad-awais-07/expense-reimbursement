package org.enterprise.expensereimbursement.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class PerformanceMonitorAspect {

    @Value("${app.monitoring.execution-threshold-ms}")
    private long executionThresholdMs;
    private static final long NS_TO_MS = 1_000_000L;

    @Around("pointcutName()")
    public Object monitor(ProceedingJoinPoint point) throws Throwable{
       long startTime = System.nanoTime();
       try {
           return point.proceed();
       } finally {
           long totalTime = (System.nanoTime() - startTime) / NS_TO_MS;
           MethodSignature signature = (MethodSignature) point.getSignature();
           log.info("Execution Time {} ms Threshold {} ms | Signature: {}",
                   totalTime,
                   executionThresholdMs,
                   signature.toShortString());
           if (totalTime > executionThresholdMs) {
                   log.warn("Execution Threshold Exceeded ({} ms > {} ms) | Signature: {} | Parameter Types: {}",
                           totalTime,
                           executionThresholdMs,
                           signature.toShortString(),
                           Arrays.toString(signature.getParameterTypes()));
           }
       }
    }

    @Pointcut("@annotation(org.enterprise.expensereimbursement.annotation.TrackExecutionTime)")
    public void pointcutName(){}
}
