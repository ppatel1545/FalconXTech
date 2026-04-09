package com.falcon.spring.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class FalconCoachingManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(FalconCoachingManagementSystemApplication.class, args);
    }
}
