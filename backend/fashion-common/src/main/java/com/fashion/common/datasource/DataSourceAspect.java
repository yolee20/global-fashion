package com.fashion.common.datasource;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 数据源切换切面
 * 拦截标注了@DataSource注解的方法，切换到指定的数据源
 */
@Slf4j
@Aspect
@Component
@Order(1)
public class DataSourceAspect {

    /**
     * 环绕通知，处理数据源切换
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(com.fashion.common.datasource.DataSource)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 获取@DataSource注解
        DataSource dataSourceAnnotation = method.getAnnotation(DataSource.class);
        DataSourceType dataSourceType = dataSourceAnnotation.value();
        boolean autoRestore = dataSourceAnnotation.autoRestore();

        // 记录切换前的数据源
        String previousDataSource = DynamicDataSource.getDataSourceKey();

        try {
            // 切换到指定数据源
            DynamicDataSource.setDataSourceKey(dataSourceType.getKey());
            log.debug("切换数据源: {} -> {}", previousDataSource, dataSourceType.getKey());

            // 执行目标方法
            return joinPoint.proceed();
        } finally {
            // 根据配置决定是否恢复到之前的数据源
            if (autoRestore) {
                DynamicDataSource.setDataSourceKey(previousDataSource);
                log.debug("恢复数据源: {}", previousDataSource);
            }
        }
    }
}