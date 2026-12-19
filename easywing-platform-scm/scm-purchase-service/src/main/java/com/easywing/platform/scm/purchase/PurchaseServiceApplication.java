package com.easywing.platform.scm.purchase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * SCM 采购服务启动类
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.easywing.platform.scm")
@EnableFeignClients(basePackages = "com.easywing.platform.scm.purchase.client")
public class PurchaseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PurchaseServiceApplication.class, args);
    }
}
