package com.example.sgj.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/*
 * @Aspect
 *   声明该类为切面类,配合 @Component 被 Spring 管理
 *   AOP 三要素: 切面(Aspect) = 切入点(Pointcut) + 通知(Advice)
 *
 * @Pointcut
 *   定义切入点,即"在哪里切"
 *   切点表达式语法:
 *     execution(修饰符 返回类型 包名.类名.方法名(参数))
 *     常用通配符: * 匹配任意, .. 匹配任意包/参数
 *     示例:
 *       execution(* com.example.sgj.service.*.*(..))
 *         → service 包下所有类的所有方法,任意参数,任意返回值
 *       execution(* com.example..*.insert*(..))
 *         → com.example 及子包下所有以 insert 开头的方法
 *       execution(* com.example.sgj.service.UserService.*(Long,..))
 *         → UserService 中第一个参数为 Long 的方法
 *       @annotation(org.springframework.transaction.annotation.Transactional)
 *         → 所有带 @Transactional 注解的方法
 *     execution 格式: execution([修饰符] 返回值 [包.类.]方法(参数) [异常])
 *
 * 通知类型:
 *   @Around:   环绕通知,可控制方法执行前后 + 修改返回值 (最强大)
 *   @Before:   前置通知,方法执行前
 *   @After:    后置通知,方法执行后 (无论是否异常)
 *   @AfterReturning: 返回通知,方法正常返回后
 *   @AfterThrowing:  异常通知,方法抛异常后
 *
 * @Around 通知方法参数:
 *   ProceedingJoinPoint: 封装了被拦截的方法信息
 *     - getTarget():       目标对象
 *     - getSignature():    方法签名 (名称/返回类型/参数类型)
 *     - getArgs():         方法参数
 *     - proceed():         执行目标方法,返回结果
 *     - proceed(args):     用新的参数执行
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /*
     * 切点方法本身是空方法体,只作为 @Pointcut 的载体
     * 方法名 serviceLayer 可以在其他通知中引用,如 @Before("serviceLayer()")
     */
    @Pointcut("execution(* com.example.sgj.service.*.*(..))")
    public void serviceLayer() {}

    @Pointcut("execution(* com.example.sgj.controller.*.*(..))")
    public void controllerLayer() {}

    /*
     * 组合切点: serviceLayer() || controllerLayer()
     * 也可以用 && (且) 和 ! (非)
     */
    @Around("serviceLayer() || controllerLayer()")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String method = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info(">> {}.{} | args={}", className, method, args);

        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed(); // 必须调用,否则目标方法不执行
        long elapsed = System.currentTimeMillis() - start;

        log.info("<< {}.{} | {}ms", className, method, elapsed);
        return result;
    }
}
