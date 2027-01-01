package org.enterprise.expensereimbursement.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.enterprise.expensereimbursement.annotation.Auditable;
import org.enterprise.expensereimbursement.constant.ActionRole;
import org.enterprise.expensereimbursement.dto.context.AuditLogContext;
import org.enterprise.expensereimbursement.dto.request.AuditLogRequestDto;
import org.enterprise.expensereimbursement.exception.InvalidEntityStateException;
import org.enterprise.expensereimbursement.service.AuditLogService;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Optional;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLoggingAspect {

    private final AuditLogService auditLogService;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();


    /**
     * Target: service methods mutating domain state i.e. approveClaim
     *
     * <p>
     *     Intercepts method execution via @Around. Captures input arguments, current authenticated user,
     *     target entity ID, execution timestamp, and writes an entry to audit_logs using AuditService
     *     (REQUIRES_NEW)
     * </p>
     * @param joinPoint specific for {@code @Around} advice
     * @return Object
     * */
    @Around(value = "pointcutName(auditable)", argNames = "joinPoint,auditable")
    public Object audit(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        String actionName = ((MethodSignature)joinPoint.getSignature()).getMethod().getName();
        String targetEntity = auditable.target();

        Optional<String> value = extractTargetId(joinPoint, auditable.targetId());
        Long targetEntityId = value.map(Long::valueOf).orElseThrow(() ->
                new InvalidEntityStateException("Invalid ID For Resource", targetEntity));
        long startTime = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long executionTime = (System.currentTimeMillis() - startTime);
            AuditLogRequestDto request = new AuditLogRequestDto(targetEntity, targetEntityId);
            AuditLogContext context = new AuditLogContext(executionTime, actionName, ActionRole.USER.name());
            auditLogService.createAudit(request, context);
            log.info("Auditlog Context: {}", context);
        }
    }

    @Pointcut("@annotation(org.enterprise.expensereimbursement.annotation.Auditable) && @annotation(auditable)")
    public void pointcutName(Auditable auditable){}

    private Optional<String> extractTargetId(ProceedingJoinPoint joinPoint, String spelExpression){
        if (spelExpression == null || spelExpression.isBlank())
            return Optional.empty();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        /*map parameter names to their runtime values*/
        EvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = nameDiscoverer.getParameterNames(method);
        if (paramNames != null){
            for (int i = 0; i < paramNames.length; i++)
                context.setVariable(paramNames[i], args[i]);
        }
        Object value = parser.parseExpression(spelExpression).getValue(context);
        return value != null ? Optional.of(String.valueOf(value)) : Optional.empty();
    }
}
