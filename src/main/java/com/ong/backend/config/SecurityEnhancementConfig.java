package com.ong.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;

/**
 * Configuração de segurança aprimorada para proteger contra vulnerabilidades comuns
 */
@Configuration
public class SecurityEnhancementConfig {

    @Bean(name = "securityEnhancementFilterChain")
    public SecurityFilterChain securityEnhancementFilterChain(HttpSecurity http) throws Exception {
        http
            // Desabilita CSRF para manter consistência com SecurityConfig
            .csrf(csrf -> csrf.disable())
            // Configura cabeçalhos de segurança
            .headers(headers -> headers
                // Proteção contra clickjacking
                .frameOptions(frame -> frame.sameOrigin())
                // Proteção contra XSS
                .xssProtection(xss -> xss
                    .headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK)
                )
                // Política de segurança de conteúdo
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline'; object-src 'none'; frame-ancestors 'self'; img-src 'self' data: https:; style-src 'self' 'unsafe-inline'; connect-src 'self' https:;")
                )
            )
            // Configuração de sessão - mantendo STATELESS conforme SecurityConfig
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            // Configuração de logout
            .logout(logout -> logout
                .deleteCookies("JSESSIONID")
                .clearAuthentication(true)
                .invalidateHttpSession(true)
            );

        return http.build();
    }
}