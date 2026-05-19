package com.example.sgj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/*
 * @SpringBootApplication
 *   组合注解 = @Configuration + @EnableAutoConfiguration + @ComponentScan
 *   - @Configuration: 标记该类为配置类,等价于 XML 中的 <beans>
 *   - @EnableAutoConfiguration: 自动装配,根据 classpath 依赖自动配置项目
 *   - @ComponentScan: 扫描当前包及子包下的 @Component/@Service/@Controller 等组件
 *   用法: 必须放在启动类上,一个项目只有一个
 */
@SpringBootApplication

/*
 * @EnableCaching
 *   开启 Spring 缓存功能
 *   配合 @Cacheable / @CacheEvict / @CachePut 使用
 *   默认使用 ConcurrentHashMap,可集成 Redis/EhCache 等
 */
@EnableCaching

/*
 * @EnableAsync
 *   开启异步执行能力
 *   配合 @Async 注解,让方法在独立线程中执行
 *   用于耗时操作不阻塞主线程,如发送邮件、写日志
 */
@EnableAsync

/*
 * @EnableScheduling
 *   开启定时任务功能
 *   配合 @Scheduled 注解,支持 cron / fixedRate / fixedDelay 三种触发方式
 */
@EnableScheduling
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
