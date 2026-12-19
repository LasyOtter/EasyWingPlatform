package com.easywing.platform.scm.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * SCM 财务服务启动类
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.easywing.platform.scm")
@EnableFeignClients(basePackages = "com.easywing.platform.scm.finance.client")
public class FinanceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceServiceApplication.class, args);
    }
}
