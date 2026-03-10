package com.quantlab.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;

import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication(scanBasePackages = { "com.quantlab.core", "com.market" })
@EnableJpaRepositories(basePackages = { "com.quantlab.core.repository", "com.market.interactive.repository" })
@EntityScan(basePackages = { "com.quantlab.core.model", "com.market.interactive.model" })
@EnableJpaAuditing
@EnableScheduling
@EnableAsync(proxyTargetClass = true)
public class QuantLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuantLabApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
