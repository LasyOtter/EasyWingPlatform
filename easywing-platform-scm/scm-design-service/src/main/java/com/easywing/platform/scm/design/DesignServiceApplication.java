package com.easywing.platform.scm.design;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * SCM 设计服务启动类
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.easywing.platform.scm")
@EnableFeignClients(basePackages = "com.easywing.platform.scm.design.client")
public class DesignServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DesignServiceApplication.class, args);
    }
}
