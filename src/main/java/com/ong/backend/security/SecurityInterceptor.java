package com.ong.backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor para aplicar medidas de segurança em todas as requisições HTTP
 */
@Component
public class SecurityInterceptor implements HandlerInterceptor {

    @Autowired
    private InputValidator inputValidator;
    
    // Utilize o inputValidator nos métodos de verificação de conteúdo suspeito
    // Por exemplo: return inputValidator.validateInput(text);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Adiciona cabeçalhos de segurança
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("X-XSS-Protection", "1; mode=block");
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Referrer-Policy", "same-origin");
        
        // Definir explicitamente o tipo de conteúdo para JSON para APIs
        if (request.getRequestURI().startsWith("/api/") || 
            request.getRequestURI().startsWith("/auth/") ||
            request.getRequestURI().startsWith("/blog/") ||
            request.getRequestURI().startsWith("/comentario/") ||
            request.getRequestURI().startsWith("/curso/") ||
            request.getRequestURI().startsWith("/doacao/") ||
            request.getRequestURI().startsWith("/evento/") ||
            request.getRequestURI().startsWith("/usuario/") ||
            request.getRequestURI().startsWith("/voluntario/")) {
            
            response.setContentType("application/json;charset=UTF-8");
        }
        
        // Verifica se a requisição contém parâmetros suspeitos
        if (containsSuspiciousContent(request)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }
        
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // Nada a fazer após o processamento da requisição
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // Nada a fazer após a conclusão da requisição
    }
    
    /**
     * Verifica se a requisição contém conteúdo suspeito que pode indicar tentativas de ataque
     * @param request Requisição HTTP
     * @return true se contém conteúdo suspeito, false caso contrário
     */
    private boolean containsSuspiciousContent(HttpServletRequest request) {
        // Verifica parâmetros da requisição
        for (String paramName : request.getParameterMap().keySet()) {
            String[] values = request.getParameterValues(paramName);
            if (values != null) {
                for (String value : values) {
                    if (containsXssPayload(value) || containsSqlInjectionPayload(value)) {
                        return true;
                    }
                }
            }
        }
        
        // Verifica o caminho da requisição
        String requestURI = request.getRequestURI();
        if (containsXssPayload(requestURI) || containsSqlInjectionPayload(requestURI)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Verifica se o texto contém possíveis payloads de XSS
     * @param text Texto a ser verificado
     * @return true se contém payload de XSS, false caso contrário
     */
    private boolean containsXssPayload(String text) {
        if (text == null) {
            return false;
        }
        
        // Usa o sanitizador do InputValidator para verificar se o texto seria alterado
        String sanitized = inputValidator.sanitizeHtml(text);
        return !text.equals(sanitized);
    }
    
    /**
     * Verifica se o texto contém possíveis payloads de injeção SQL
     * @param text Texto a ser verificado
     * @return true se contém payload de injeção SQL, false caso contrário
     */
    private boolean containsSqlInjectionPayload(String text) {
        if (text == null) {
            return false;
        }
        
        // Usa o sanitizador do InputValidator para verificar se o texto seria alterado
        String sanitized = inputValidator.sanitizeSql(text);
        return !text.equals(sanitized);
    }
}