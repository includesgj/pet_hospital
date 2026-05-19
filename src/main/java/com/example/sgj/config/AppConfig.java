package com.example.sgj.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CommonsRequestLoggingFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
 * @Configuration
 *   标记该类为配置类,等价于 Spring XML 中的 <beans>
 *   类中 @Bean 方法返回的对象会被 Spring 容器管理
 *   @Configuration 类本身也是 Spring Bean
 */
@Configuration
public class AppConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

    /*
     * @Value
     *   从配置文件 (application.properties/yml) 或环境变量中注入值
     *   语法:
     *     @Value("${app.name}")        直接取值
     *     @Value("${app.port:8080}")   带默认值,若未配置则用 8080
     *     @Value("#{2 * 3}")           SpEL 表达式
     *     @Value("${JAVA_HOME}")       读取环境变量
     */
    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    /*
     * @PostConstruct
     *   Bean 初始化完成后自动调用
     *   用于: 资源初始化、数据预热、连接建立
     *   Spring 容器创建 Bean → 依赖注入 → @PostConstruct → Bean 就绪
     */
    /*
     * addCorsMappings
     *   全局跨域配置,实现 WebMvcConfigurer 接口
     *   addMapping("/**")        对所有路径生效
     *   allowedOriginPatterns    允许的源 (使用 * 匹配,新版替代 allowedOrigins)
     *   allowedMethods           允许的 HTTP 方法, * 表示全部
     *   allowedHeaders           允许的请求头, * 表示全部
     *   allowCredentials         是否允许携带 Cookie
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @PostConstruct
    public void init() {
        log.info("{} v{} started", appName, appVersion);
    }

    /*
     * @PreDestroy
     *   Bean 销毁前自动调用
     *   用于: 释放资源、关闭连接、清理临时文件
     *   注意: 仅 singleton Bean 会执行
     */
    @PreDestroy
    public void destroy() {
        log.info("{} v{} shutting down", appName, appVersion);
    }

    /*
     * @Bean
     *   方法返回值作为一个 Bean 注册到 Spring 容器
     *   方法名即为 Bean 名称 (也可用 @Bean("name") 指定)
     *   默认单例 (可用 @Scope("prototype") 改为多例)
     *
     *   initMethod / destroyMethod 属性可指定初始化和销毁方法
     *
     *   与 @Component 的区别:
     *   - @Bean: 用在方法上,适合注册第三方库对象
     *   - @Component: 用在类上,适合自己的类
     */
    @Bean
    public CommonsRequestLoggingFilter requestLoggingFilter() {
        CommonsRequestLoggingFilter filter = new CommonsRequestLoggingFilter();
        filter.setIncludeQueryString(true);
        filter.setIncludePayload(true);
        filter.setMaxPayloadLength(1000);
        return filter;
    }
}
