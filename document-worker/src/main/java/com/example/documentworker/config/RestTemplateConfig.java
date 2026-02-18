package com.example.documentworker.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean("documentRestTemplate")
    public RestTemplate documentRestTemplate(RestTemplateBuilder builder, DocumentClientProperties properties) {
        return builder.rootUri(properties.url()).build();
    }

}
