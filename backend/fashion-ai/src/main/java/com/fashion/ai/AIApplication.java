package com.fashion.ai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * AI服务启动类
 * 负责GPT-4V图像分析、穿搭推荐等AI功能
 *
 * @author Fashion Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.fashion.ai", "com.fashion.common"})
@MapperScan("com.fashion.ai.mapper")
public class AIApplication {

    /**
     * 应用主入口
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AIApplication.class, args);
    }
}