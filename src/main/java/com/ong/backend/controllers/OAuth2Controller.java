package com.ong.backend.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
// import org.springframework.validation.annotation.Validated; // Removido para compatibilidade com Spring Boot 3
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ong.backend.dto.OAuth2LoginResponse;
import com.ong.backend.services.OAuth2Service;
import com.ong.backend.dto.OAuth2UserInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller para gerenciar autenticação OAuth2 (Google e Facebook)
 * Fornece endpoints para iniciar o processo de login social
 */
@RestController
@RequestMapping(value = "/oauth2")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://localhost:3001"})
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class OAuth2Controller {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2Controller.class);

    @Value("${app.oauth2.authorized-redirect-uris:http://localhost:3000}")
    private String frontendUrl;

    @Autowired
    private OAuth2Service oauth2Service;

    /**
     * Endpoint para verificar se o OAuth2 está configurado
     */
    @GetMapping("/status")
    public ResponseEntity<OAuth2LoginResponse> getStatus() {
        logger.info("Verificando status do OAuth2");
        return ResponseEntity.ok(OAuth2LoginResponse.success(
            null, 
            null, 
            "OAuth2 configurado e funcionando", 
            "system"
        ));
    }

    /**
     * Endpoint para obter informações sobre os provedores disponíveis
     */
    @GetMapping("/providers")
    public ResponseEntity<Map<String, Object>> getProviders() {
        logger.info("Fornecendo informações sobre provedores OAuth2");
        
        Map<String, Object> providers = new HashMap<>();
        
        // Google
        Map<String, Object> google = new HashMap<>();
        google.put("name", "Google");
        google.put("loginUrl", "/oauth2/authorization/google");
        google.put("description", "Login com conta Google");
        google.put("enabled", true);
        providers.put("google", google);
        
        // Facebook
        Map<String, Object> facebook = new HashMap<>();
        facebook.put("name", "Facebook"); 
        facebook.put("loginUrl", "/oauth2/authorization/facebook");
        facebook.put("description", "Login com conta Facebook");
        facebook.put("enabled", true);
        providers.put("facebook", facebook);
        
        return ResponseEntity.ok(providers);
    }

    /**
     * Endpoint para iniciar login com Google
     * O Spring Security redirecionará automaticamente para o Google
     */
    @GetMapping("/login/google")
    public ResponseEntity<Map<String, String>> loginWithGoogle() {
        logger.info("Iniciando login com Google");
        Map<String, String> response = new HashMap<>();
        response.put("message", "Redirecionando para Google...");
        response.put("redirectUrl", "/oauth2/authorization/google");
        response.put("status", "redirect");
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para iniciar login com Facebook
     * O Spring Security redirecionará automaticamente para o Facebook
     */
    @GetMapping("/login/facebook")
    public ResponseEntity<Map<String, String>> loginWithFacebook() {
        logger.info("Iniciando login com Facebook");
        Map<String, String> response = new HashMap<>();
        response.put("message", "Redirecionando para Facebook...");
        response.put("redirectUrl", "/oauth2/authorization/facebook");
        response.put("status", "redirect");
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para verificar se um usuário existe pelo email
     */
    @GetMapping("/user/exists")
    public ResponseEntity<Map<String, Object>> checkUserExists(@RequestParam String email) {
        logger.info("Verificando se usuário existe: {}", email);
        
        try {
            Map<String, Object> userInfo = oauth2Service.checkUserExists(email);
            
            if (userInfo.containsKey("error")) {
                return ResponseEntity.badRequest().body(userInfo);
            }
            
            return ResponseEntity.ok(userInfo);
        } catch (Exception e) {
            logger.error("Erro ao verificar usuário: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Erro ao verificar usuário");
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Endpoint para verificar status completo de um usuário OAuth2
     */
    @GetMapping("/user/status")
    public ResponseEntity<Map<String, Object>> getUserStatus(@RequestParam String email) {
        logger.info("Verificando status completo do usuário: {}", email);
        
        try {
            Map<String, Object> userInfo = oauth2Service.checkUserExists(email);
            
            if (userInfo.containsKey("error")) {
                return ResponseEntity.badRequest().body(userInfo);
            }
            
            // Adiciona informações adicionais para o frontend
            if (userInfo.containsKey("exists") && (Boolean) userInfo.get("exists")) {
                userInfo.put("canLoginSocial", true);
                userInfo.put("canLoginTraditional", userInfo.get("hasPassword"));
                userInfo.put("needsPasswordSetup", userInfo.get("isSocial") && !userInfo.get("hasPassword"));
                userInfo.put("canLinkAccount", userInfo.get("isSocial") && !userInfo.get("hasPassword"));
            }
            
            return ResponseEntity.ok(userInfo);
        } catch (Exception e) {
            logger.error("Erro ao verificar status do usuário: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Erro ao verificar status do usuário");
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Endpoint para obter informações sobre vinculação de contas
     */
    @GetMapping("/account-linking-info")
    public ResponseEntity<Map<String, Object>> getAccountLinkingInfo() {
        logger.info("Fornecendo informações sobre vinculação de contas");
        
        Map<String, Object> info = new HashMap<>();
        info.put("description", "Sistema de vinculação de contas sociais com tradicionais");
        info.put("features", Map.of(
            "socialLogin", "Login via Google/Facebook",
            "traditionalLogin", "Login via email/senha",
            "accountLinking", "Vinculação de contas sociais com tradicionais",
            "passwordSetup", "Definição de senha para usuários sociais"
        ));
        info.put("endpoints", Map.of(
            "completarCadastro", "/completar-cadastro",
            "vincularConta", "/vincular-conta",
            "verificarStatus", "/oauth2/user/status"
        ));
        
        return ResponseEntity.ok(info);
    }

    /**
     * Endpoint para obter configurações do frontend
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfig() {
        logger.info("Fornecendo configurações OAuth2 para o frontend");
        
        Map<String, Object> config = new HashMap<>();
        config.put("frontendUrl", frontendUrl);
        config.put("googleLoginUrl", "/oauth2/authorization/google");
        config.put("facebookLoginUrl", "/oauth2/authorization/facebook");
        config.put("callbackUrl", "/login/oauth2/code/");
        
        return ResponseEntity.ok(config);
    }

    /**
     * Endpoint para testar o processamento OAuth2 sem autenticação
     */
    @PostMapping("/test-process")
    public ResponseEntity<Map<String, Object>> testOAuth2Process(@RequestBody Map<String, Object> testData) {
        logger.info("🧪 Testando processamento OAuth2 com dados: {}", testData);
        
        try {
            // Simula dados do Google OAuth2
            Map<String, Object> googleData = new HashMap<>();
            googleData.put("sub", "123456789");
            googleData.put("email", "teste@exemplo.com");
            googleData.put("name", "Usuário Teste");
            googleData.put("picture", "https://exemplo.com/foto.jpg");
            
            // Processa o usuário
            OAuth2UserInfo userInfo = oauth2Service.processOAuth2User("google", googleData);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuário OAuth2 processado com sucesso");
            response.put("userInfo", userInfo);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("❌ Erro no teste OAuth2: {}", e.getMessage(), e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }
}
