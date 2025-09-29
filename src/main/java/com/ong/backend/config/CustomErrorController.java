package com.ong.backend.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controlador personalizado para substituir o comportamento padrão do WhitelabelErrorController
 * e garantir que todas as respostas de erro sejam retornadas como JSON em vez de HTML.
 */
@Controller
public class CustomErrorController implements ErrorController {

    /**
     * Manipula todos os erros e retorna uma resposta JSON em vez de HTML
     * @param request A requisição HTTP
     * @return Uma resposta JSON com informações sobre o erro
     */
    @RequestMapping(value = "/error", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleError(HttpServletRequest request) {
        // Obtém o status do erro
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
        String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");
        
        if (statusCode == null) {
            statusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }
        
        if (errorMessage == null || errorMessage.isBlank()) {
            errorMessage = "Ocorreu um erro ao processar sua requisição";
        }
        
        // Cria uma resposta JSON
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", statusCode);
        errorResponse.put("error", HttpStatus.valueOf(statusCode).getReasonPhrase());
        errorResponse.put("message", errorMessage);
        errorResponse.put("path", requestUri);
        
        return ResponseEntity.status(statusCode).body(errorResponse);
    }
}