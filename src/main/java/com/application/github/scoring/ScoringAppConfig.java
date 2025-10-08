package com.application.github.scoring;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ScoringAppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}