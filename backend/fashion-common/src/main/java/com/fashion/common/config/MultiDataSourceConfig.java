package com.fashion.common.config;

import com.fashion.common.datasource.DataSourceType;
import com.fashion.common.datasource.DynamicDataSource;
import com.fashion.common.datasource.MultiDataSourceProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.Map;

/**
 * 多数据源配置类
 * 配置动态数据源路由，支持运行时切换不同数据库
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(MultiDataSourceProperties.class)
public class MultiDataSourceConfig {

    private final MultiDataSourceProperties multiDataSourceProperties;

    /**
     * 配置动态数据源
     * 将所有数据源注册到DynamicDataSource中
     *
     * @return DynamicDataSource
     */
    @Bean
    @Primary
    public DataSource dynamicDataSource() {
        DynamicDataSource dynamicDataSource = new DynamicDataSource();

        // 构建所有数据源
        Map<Object, Object> dataSources = multiDataSourceProperties.buildDataSources();
        dynamicDataSource.setTargetDataSources(dataSources);

        // 设置默认数据源（使用当前服务对应的数据源）
        String defaultDataSourceKey = determineDefaultDataSource();
        Object defaultDataSource = dataSources.get(defaultDataSourceKey);
        
        if (defaultDataSource != null) {
            dynamicDataSource.setDefaultTargetDataSource(defaultDataSource);
            log.info("多数据源配置完成，默认数据源: {}", defaultDataSourceKey);
        } else {
            log.warn("未找到默认数据源: {}, 将使用系统默认", defaultDataSourceKey);
        }

        return dynamicDataSource;
    }

    /**
     * 根据服务名称确定默认数据源
     * 通过环境变量或系统属性获取spring.application.name
     *
     * @return 默认数据源key
     */
    private String determineDefaultDataSource() {
        String appName = System.getenv("SPRING_APPLICATION_NAME");
        if (appName == null || appName.isEmpty()) {
            appName = System.getProperty("spring.application.name");
        }

        if (appName != null) {
            return switch (appName) {
                case "fashion-user" -> DataSourceType.USER.getKey();
                case "fashion-quiz" -> DataSourceType.QUIZ.getKey();
                case "fashion-ai" -> DataSourceType.AI.getKey();
                case "fashion-order" -> DataSourceType.ORDER.getKey();
                case "fashion-notification" -> DataSourceType.NOTIFICATION.getKey();
                default -> DataSourceType.DEFAULT.getKey();
            };
        }

        log.warn("无法确定服务名称，使用默认数据源");
        return DataSourceType.DEFAULT.getKey();
    }
}