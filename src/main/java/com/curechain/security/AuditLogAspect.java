package com.curechain.security;

import com.curechain.entity.AuditLog;
import com.curechain.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogRepository auditLogRepository;

    @Pointcut("execution(* com.curechain.controller.AuthController.login(..))")
    public void loginPointcut() {
    }

    @Pointcut("execution(* com.curechain.controller.PatientController.uploadRecord(..))")
    public void uploadRecordPointcut() {
    }

    @Pointcut("execution(* com.curechain.controller.PatientController.approveAccess(..))")
    public void approveAccessPointcut() {
    }

    @AfterReturning("loginPointcut() || uploadRecordPointcut() || approveAccessPointcut()")
    public void logSuccessfulAction(JoinPoint joinPoint) {
        saveLog(joinPoint, "SUCCESS", null);
    }

    @AfterThrowing(pointcut = "loginPointcut() || uploadRecordPointcut() || approveAccessPointcut()", throwing = "ex")
    public void logFailedAction(JoinPoint joinPoint, Exception ex) {
        saveLog(joinPoint, "FAILURE", ex.getMessage());
    }

    private void saveLog(JoinPoint joinPoint, String status, String errorMessage) {
        String email = "SYSTEM";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            email = SecurityContextHolder.getContext().getAuthentication().getName();
        }

        String methodName = joinPoint.getSignature().getName();
        String action = switch (methodName) {
            case "login" -> "LOGIN_ATTEMPT";
            case "uploadRecord" -> "RECORD_UPLOAD";
            case "approveAccess" -> "ACCESS_APPROVAL";
            default -> methodName;
        };

        AuditLog log = AuditLog.builder()
                .userEmail(email)
                .action(action)
                .status(status)
                .details(errorMessage != null ? "Error: " + errorMessage : "Method called: " + methodName)
                .build();

        auditLogRepository.save(log);
    }
}
