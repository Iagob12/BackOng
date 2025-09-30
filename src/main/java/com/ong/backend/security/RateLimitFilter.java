package com.ong.backend.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro para aplicar limitação de taxa nas requisições HTTP
 */
@Component
@Order(1) // Alta prioridade para executar antes de outros filtros
public class RateLimitFilter extends OncePerRequestFilter {

    @Autowired
    private RateLimiter rateLimiter;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // Obtém o endereço IP do cliente
        String ipAddress = getClientIpAddress(request);
        
        // Verifica se é um endpoint sensível
        boolean isSensitiveEndpoint = isSensitiveEndpoint(request.getRequestURI());
        
        // Aplica limitação de taxa
        boolean isRateLimited;
        if (isSensitiveEndpoint) {
            isRateLimited = rateLimiter.isSensitiveEndpointRateLimited(ipAddress);
        } else {
            isRateLimited = rateLimiter.isRateLimited(ipAddress);
        }
        
        if (isRateLimited) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Muitas requisições. Por favor, tente novamente mais tarde.");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * Obtém o endereço IP do cliente, considerando possíveis proxies
     * @param request Requisição HTTP
     * @return Endereço IP do cliente
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // Pega o primeiro IP da lista (cliente original)
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
    
    /**
     * Verifica se o URI da requisição corresponde a um endpoint sensível
     * @param uri URI da requisição
     * @return true se for um endpoint sensível, false caso contrário
     */
    private boolean isSensitiveEndpoint(String uri) {
        return uri.contains("/login") || 
               uri.contains("/auth") || 
               uri.contains("/senha") || 
               uri.contains("/cadastro") || 
               uri.contains("/admin") ||
               uri.contains("/oauth2") ||
               uri.contains("/completar-cadastro") ||
               uri.contains("/vincular-conta");
    }
}