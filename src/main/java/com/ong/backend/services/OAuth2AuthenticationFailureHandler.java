package com.ong.backend.services;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handler para processar falhas na autenticação OAuth2
 * Redireciona o usuário para a URL de erro com informações sobre o problema
 */
@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Value("${app.oauth2.authorized-redirect-uris:http://localhost:8080/oauth2-test.html}")
    private String redirectUri;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
        
        // Constrói a URL de redirecionamento com informações de erro
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
            .queryParam("success", "false")
            .queryParam("error", exception.getMessage())
            .queryParam("errorType", exception.getClass().getSimpleName())
            .build().toUriString();
        
        // Redireciona para a URL de erro
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
