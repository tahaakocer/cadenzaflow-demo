package com.pia.cadenzaflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
public class SecurityConfig {

    // CHAIN-1: Camunda WebApp tamamen Spring Security dışında kalsın
    @Bean
    @Order(1)
    public SecurityFilterChain camundaChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/camunda/**")  // sadece camunda webapp path
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // Bu path’te Spring login mekanizmalarını da kapatıyoruz:
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .oauth2Login(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf.ignoringRequestMatchers("/camunda/**")); // Camunda kendi CSRF’ini yönetir
        return http.build();
    }

    // CHAIN-2: Uygulamanın geri kalanı (senin endpointlerin)
    @Bean
    @Order(2)
    public SecurityFilterChain appChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Camunda engine REST’i nasıl istiyorsan öyle ayarla:
                        // .requestMatchers("/engine-rest/**").authenticated()
                        .anyRequest().permitAll() // (başlangıç için açık bırakıyorum; ihtiyacına göre sıkılaştır)
                )
                // UI login ihtiyacın yoksa kapat; client-credentials için gerekmez:
                .oauth2Login(AbstractHttpConfigurer::disable)
                // İstersen httpBasic açık kalsın (örnek):
                .httpBasic(Customizer.withDefaults())
                .formLogin(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
