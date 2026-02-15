package com.neuro.aspect;

import com.neuro.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoggingAspect {
    LogService logService;
    HttpServletRequest httpServletRequest;



    @Around("execution(* com.neuro.controller..*(..))")
    public Object logControllerActions(ProceedingJoinPoint joinPoint) throws Throwable{
        long start = System.currentTimeMillis();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = (authentication != null) ? authentication.getName() : "Anonymous";

        String methodName = joinPoint.getSignature().getName();
        String endpoint = httpServletRequest.getRequestURI();
        String httpMethod = httpServletRequest.getMethod();

        Object result;
        try{
            result = joinPoint.proceed();
        }catch (Exception e){
            long duration = System.currentTimeMillis() - start;
            logService.saveLog(userId, "ERROR", endpoint, httpMethod, "Exception in " + methodName + ": " + e.getMessage(), duration);
            throw e;
        }
        long duration = System.currentTimeMillis() - start;
        String action = "CALL_"+ httpMethod;
        String message = String.format("User %s called %s (%s) successfully", userId, action, duration);
        logService.saveLog(userId,action,endpoint,httpMethod,message,duration);
        return result;
    }

}
