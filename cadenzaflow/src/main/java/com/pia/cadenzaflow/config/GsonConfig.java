package com.pia.cadenzaflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GsonConfig {
    @Bean
    public com.google.gson.Gson gson() {
        return new com.google.gson.GsonBuilder().create();
    }
}
