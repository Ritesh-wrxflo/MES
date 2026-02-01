package com.mes.digitalfactory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication(scanBasePackages = { "com.mes.digitalfactory", "com.mes.common" })
@EnableDiscoveryClient
@EnableJpaAuditing
public class DigitalFactoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(DigitalFactoryApplication.class, args);
    }
}
