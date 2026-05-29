package com.example.aiqa.aop;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Aspect//标识当前是一个AOP类
public class RecordTimeAspect {
    //切入点表达式
    @Pointcut("execution(* com.example.aiqa.service.*.*(..))")
    public void servicePointcut() {}

    //引用切入点表达式
    @Around("servicePointcut()")

    //通知方法
    public Object recordTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        //执行原始的方法
        Object result = joinPoint.proceed();
        long end = System.currentTimeMillis();
        /**
         * {}是占位符
         * joinPoint.getSignature()：方法所属类、修饰符、参数类型等更完整信息
         * joinPoint.getSignature().getName()：方法名
         */
        log.info("方法{}耗时{}毫秒", joinPoint.getSignature().getName(), (end - start));
        return result;
    }
}
