package com.example.aiqa.aspect;

import com.alibaba.fastjson2.JSON;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
public class WebLogAspect {

    /**
     * 拦截 controller 包下的所有接口方法
     */
    @Pointcut("execution(* com.example.aiqa.controller..*.*(..))")
    public void controllerPointcut() {
    }
    //切入点表达式
    @Around("controllerPointcut()")
    //引用切入点表达式
    public Object recordWebLog(ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        HttpServletRequest request = attributes == null ? null : attributes.getRequest();

        String requestUri = request == null ? "" : request.getRequestURI();
        String requestMethod = request == null ? "" : request.getMethod();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        Object[] args = joinPoint.getArgs();

        try {
            Object result = joinPoint.proceed();

            long duration = System.currentTimeMillis() - startTime;

            log.info(
                    "接口访问成功 | 请求方式: {} | 请求地址: {} | 方法: {}.{} | 耗时: {}ms | 返回结果: {}",
                    requestMethod,
                    requestUri,
                    className,
                    methodName,
                    duration,
                    JSON.toJSONString(result)
            );

            return result;

        } catch (Throwable e) {

            long duration = System.currentTimeMillis() - startTime;

            log.error(
                    "接口访问异常 | 请求方式: {} | 请求地址: {} | 方法: {}.{} | 耗时: {}ms | 异常信息: {}",
                    requestMethod,
                    requestUri,
                    className,
                    methodName,
                    duration,
                    e.getMessage(),
                    e
            );

            throw e;
        }
    }
}