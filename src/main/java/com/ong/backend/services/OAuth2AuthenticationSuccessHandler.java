package com.ong.backend.services;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.ong.backend.dto.OAuth2LoginResponse;
import com.ong.backend.dto.OAuth2UserInfo;
import com.ong.backend.services.CustomOAuth2UserService.CustomOAuth2User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handler para processar o sucesso da autenticação OAuth2
 * Gera o token JWT e redireciona o usuário para a URL de sucesso
 */
@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);

    @Value("${app.oauth2.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.oauth2.authorized-redirect-uris:http://localhost:3000/oauth2-callback}")
    private String redirectUri;

    @Autowired
    @Lazy
    private OAuth2Service oauth2Service;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        
        try {
            logger.info("=== OAUTH2 AUTHENTICATION SUCCESS HANDLER INICIADO ===");
            logger.info("Principal class: {}", authentication.getPrincipal().getClass().getSimpleName());
            
            // Obtém o usuário OAuth2 autenticado
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            logger.info("OAuth2User class: {}", oauth2User.getClass().getSimpleName());
            
            if (oauth2User instanceof CustomOAuth2User) {
                logger.info("✅ Usando CustomOAuth2User");
                CustomOAuth2User customUser = (CustomOAuth2User) oauth2User;
                
                logger.info("📋 Dados do usuário customizado:");
                logger.info("  - ID: {}", customUser.getId());
                logger.info("  - Nome: {}", customUser.getName());
                logger.info("  - Email: {}", customUser.getEmail());
                logger.info("  - Provider: {}", customUser.getProvider());
                
                // Gera o token JWT
                logger.info("🔑 Gerando token JWT...");
                String token = oauth2Service.generateOAuth2Token(customUser.getUserInfo());
                logger.info("✅ Token JWT gerado com sucesso");
                
                // Cria a resposta de sucesso
                OAuth2LoginResponse loginResponse = OAuth2LoginResponse.success(
                    token,
                    customUser.getEmail(),
                    customUser.getName(),
                    customUser.getProvider()
                );
                
                // Constrói a URL de redirecionamento com parâmetros diretos
                String targetUrl;
                
                // Se o usuário precisa definir senha, redireciona para a página de completar cadastro
                if (customUser.getUserInfo().isNeedsPassword()) {
                    targetUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                        .path("/completar-cadastro")
                        .queryParam("token", token)
                        .queryParam("email", customUser.getEmail())
                        .queryParam("name", customUser.getName())
                        .queryParam("provider", customUser.getProvider())
                        .build().toUriString();
                } else {
                    targetUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                        .path("/oauth2-callback")
                        .queryParam("success", "true")
                        .queryParam("token", token)
                        .queryParam("email", customUser.getEmail())
                        .queryParam("name", customUser.getName())
                        .queryParam("provider", customUser.getProvider())
                        .queryParam("needsPassword", customUser.getUserInfo().isNeedsPassword())
                        .queryParam("accountLinked", customUser.getUserInfo().isAccountLinked())
                        .build().toUriString();
                }
                
                logger.info("🔄 Redirecionando para: {}", targetUrl);
                
                // Redireciona para a URL de sucesso
                getRedirectStrategy().sendRedirect(request, response, targetUrl);
                
            } else {
                logger.warn("⚠️ Usando fallback para usuário OAuth2 padrão");
                // Fallback para usuários OAuth2 padrão
                handleStandardOAuth2User(oauth2User, request, response);
            }
            
        } catch (Exception e) {
            logger.error("❌ ERRO no OAuth2AuthenticationSuccessHandler: {}", e.getMessage(), e);
            // Em caso de erro, redireciona para URL de erro
            String errorUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                .path("/oauth2-callback")
                .queryParam("success", "false")
                .queryParam("error", "Erro ao processar autenticação OAuth2: " + e.getMessage())
                .build().toUriString();
            
            logger.info("🔄 Redirecionando para URL de erro: {}", errorUrl);
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
        }
    }

    /**
     * Handler para usuários OAuth2 padrão (fallback)
     */
    private void handleStandardOAuth2User(OAuth2User oauth2User, HttpServletRequest request, 
            HttpServletResponse response) throws IOException {
        
        try {
            logger.info("🔄 Processando usuário OAuth2 padrão (fallback)");
            
            // Extrai informações básicas do usuário
            String email = oauth2User.getAttribute("email");
            String name = oauth2User.getName();
            
            logger.info("📋 Dados extraídos do usuário padrão:");
            logger.info("  - Email: {}", email);
            logger.info("  - Nome: {}", name);
            
            if (email != null) {
                logger.info("⚙️ Processando usuário através do OAuth2Service...");
                // Processa o usuário através do OAuth2Service para garantir que seja salvo
                OAuth2UserInfo processedUserInfo = oauth2Service.processOAuth2User("google", oauth2User.getAttributes());
                logger.info("✅ Usuário processado com sucesso: ID={}", processedUserInfo.getId());
                
                // Gera o token
                logger.info("🔑 Gerando token JWT...");
                String token = oauth2Service.generateOAuth2Token(processedUserInfo);
                logger.info("✅ Token JWT gerado com sucesso");
                
                // Redireciona com sucesso
                String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                    .path("/oauth2-callback")
                    .queryParam("success", "true")
                    .queryParam("token", token)
                    .queryParam("email", email)
                    .queryParam("name", name)
                    .build().toUriString();
                
                logger.info("🔄 Redirecionando para: {}", targetUrl);
                getRedirectStrategy().sendRedirect(request, response, targetUrl);
            } else {
                logger.error("❌ Email não encontrado no usuário OAuth2 padrão");
                throw new RuntimeException("Email não encontrado no usuário OAuth2");
            }
            
        } catch (Exception e) {
            logger.error("❌ ERRO ao processar usuário OAuth2 padrão: {}", e.getMessage(), e);
            // Redireciona com erro
            String errorUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                .path("/oauth2-callback")
                .queryParam("success", "false")
                .queryParam("error", "Erro ao processar usuário OAuth2 padrão: " + e.getMessage())
                .build().toUriString();
            
            logger.info("🔄 Redirecionando para URL de erro: {}", errorUrl);
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
        }
    }
}
