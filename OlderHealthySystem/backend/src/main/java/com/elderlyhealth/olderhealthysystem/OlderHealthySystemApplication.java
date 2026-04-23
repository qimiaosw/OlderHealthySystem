package com.elderlyhealth.olderhealthysystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan("com.elderlyhealth.olderhealthysystem.entity")  // 🎯 显式扫描实体
@EnableJpaRepositories("com.elderlyhealth.olderhealthysystem.repository")  // 🎯 显式扫描Repository
@SpringBootApplication
public class OlderHealthySystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OlderHealthySystemApplication.class, args);
    }

}
