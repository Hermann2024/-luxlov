package com.luxlov.messaging;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.luxlov.messaging")
@EntityScan(basePackages = {"com.luxlov.common.model", "com.luxlov.messaging.model"})
@EnableJpaRepositories(basePackages = "com.luxlov.messaging.repository")
@EnableDiscoveryClient
@EnableFeignClients
public class MessagingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessagingServiceApplication.class, args);
    }
}
