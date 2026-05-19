package com.fashion.quiz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * Quiz服务启动类
 * 负责体型识别、风格偏好、穿搭场景等Quiz流程管理
 *
 * @author Fashion Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.fashion.quiz", "com.fashion.common"})
@MapperScan("com.fashion.quiz.mapper")
public class QuizApplication {

    /**
     * 应用主入口
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(QuizApplication.class, args);
    }
}