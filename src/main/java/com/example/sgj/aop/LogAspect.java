package com.example.sgj.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Pointcut("execution(* com.example.sgj.service.*.*(..))")
    public void serviceLayer() {}

    @Pointcut("execution(* com.example.sgj.controller.*.*(..))")
    public void controllerLayer() {}

    @Around("serviceLayer() || controllerLayer()")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String method = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // 过滤掉 MultipartFile 等大对象,避免日志爆满
        Object[] safeArgs = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            if (args[i] != null && args[i].getClass().getName().startsWith("org.springframework.web.multipart")) {
                safeArgs[i] = "[MultipartFile]";
            } else {
                safeArgs[i] = args[i];
            }
        }

        log.info(">> {}.{} | args={}", className, method, safeArgs);

        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long elapsed = System.currentTimeMillis() - start;

        log.info("<< {}.{} | {}ms", className, method, elapsed);
        return result;
    }

    /*
     * 权限校验模拟
     * 拦截所有 /api/ 开头的请求,检查是否有 token 请求头
     * 仅打印日志,不做真正拦截 (教学演示用)
     */
    @Pointcut("execution(* com.example.sgj.controller.*.*(..))")
    public void apiLayer() {}

    @Around("apiLayer()")
    public Object mockAuthCheck(ProceedingJoinPoint joinPoint) throws Throwable {
        // 模拟: 检查请求中的 Authorization 头
        // 在实际项目中这里会接入 Spring Security 或 JWT 校验
        log.debug("[AUTH] 权限校验通过 (演示模式)");
        return joinPoint.proceed();
    }
}
