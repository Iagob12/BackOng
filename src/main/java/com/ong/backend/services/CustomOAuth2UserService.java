package com.ong.backend.services;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import com.ong.backend.dto.OAuth2UserInfo;
import java.util.Collections;
import java.util.Collection;

/**
 * Serviço customizado para processar usuários OAuth2
 * Integra com o Spring Security OAuth2
 */
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger logger = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    @Autowired
    @Lazy
    private OAuth2Service oauth2Service;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        try {
            logger.info("=== CUSTOM OAUTH2 USER SERVICE INICIADO ===");
            logger.info("Provedor: {}", userRequest.getClientRegistration().getRegistrationId());
            logger.info("Client ID: {}", userRequest.getClientRegistration().getClientId());
            
            // Obtém o usuário padrão do OAuth2
            logger.info("🔄 Obtendo usuário padrão do OAuth2...");
            OAuth2User oauth2User = super.loadUser(userRequest);
            logger.info("✅ Usuário padrão OAuth2 obtido com sucesso");
            
            // Identifica o provedor (Google, Facebook, etc.)
            String provider = userRequest.getClientRegistration().getRegistrationId();
            logger.info("🔍 Provedor identificado: {}", provider);
            
            // Obtém os atributos do usuário
            Map<String, Object> attributes = oauth2User.getAttributes();
            logger.info("📋 Atributos OAuth2 obtidos: {} campos", attributes.size());
            logger.info("📋 Atributos principais: {}", attributes);
            
            // Processa o usuário através do nosso serviço
            logger.info("⚙️ Processando usuário através do OAuth2Service...");
            OAuth2UserInfo userInfo = oauth2Service.processOAuth2User(provider, attributes);
            logger.info("✅ Usuário processado com sucesso: ID={}, Nome='{}', Email='{}'", 
                userInfo.getId(), userInfo.getName(), userInfo.getEmail());
            
            // Retorna um OAuth2User customizado com as informações processadas
            logger.info("🔄 Criando OAuth2User customizado...");
            CustomOAuth2User customUser = new CustomOAuth2User(userInfo, attributes);
            logger.info("✅ OAuth2User customizado criado com sucesso");
            
            return customUser;
            
        } catch (Exception e) {
            logger.error("❌ ERRO CRÍTICO no CustomOAuth2UserService: {}", e.getMessage(), e);
            throw new OAuth2AuthenticationException("Erro ao processar usuário OAuth2: " + e.getMessage());
        }
    }

    /**
     * Classe interna para representar um usuário OAuth2 customizado
     */
    public static class CustomOAuth2User implements OAuth2User {
        
        private static final Logger logger = LoggerFactory.getLogger(CustomOAuth2User.class);
        
        private final OAuth2UserInfo userInfo;
        private final Map<String, Object> attributes;

        public CustomOAuth2User(OAuth2UserInfo userInfo, Map<String, Object> attributes) {
            this.userInfo = userInfo;
            this.attributes = attributes;
            logger.info("🏗️ CustomOAuth2User construído: Nome='{}', Email='{}', Provider='{}'", 
                userInfo.getName(), userInfo.getEmail(), userInfo.getProvider());
        }

        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }

        @Override
        public String getName() {
            String name = userInfo.getName();
            logger.debug("📝 Nome solicitado: '{}'", name);
            return name;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            // Retorna uma autoridade padrão para usuários OAuth2
            String authority = "ROLE_USUARIO";
            logger.debug("🔐 Autoridade retornada: {}", authority);
            return Collections.singletonList(new SimpleGrantedAuthority(authority));
        }

        public OAuth2UserInfo getUserInfo() {
            return userInfo;
        }

        public String getEmail() {
            String email = userInfo.getEmail();
            logger.debug("📧 Email solicitado: '{}'", email);
            return email;
        }

        public String getProvider() {
            String provider = userInfo.getProvider();
            logger.debug("🌐 Provedor solicitado: '{}'", provider);
            return provider;
        }

        public String getId() {
            String id = userInfo.getId();
            logger.debug("🆔 ID solicitado: '{}'", id);
            return id;
        }
    }
}
