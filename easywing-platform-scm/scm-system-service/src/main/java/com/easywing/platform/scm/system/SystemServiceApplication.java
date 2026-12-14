package com.easywing.platform.scm.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * SCM 系统服务启动类
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.easywing.platform.scm")
@EnableFeignClients(basePackages = "com.easywing.platform.scm.system.client")
@EnableScheduling
public class SystemServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemServiceApplication.class, args);
    }
}
