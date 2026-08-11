package com.coachingerp;

import com.coachingerp.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableConfigurationProperties(JwtProperties.class)
@EnableScheduling
public class CoachingErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoachingErpApplication.class, args);
    }
}
