package com.ong.backend.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ong.backend.dto.OAuth2UserInfo;
import com.ong.backend.entities.StatusRole;
import com.ong.backend.entities.Usuario;
import com.ong.backend.enums.SocialProvider;
import com.ong.backend.enums.TipoCadastro;
import com.ong.backend.repositories.UsuarioRepository;

/**
 * Serviço para processar autenticação OAuth2 (Google e Facebook)
 * Integra com o sistema de usuários existente
 */
@Service
@Transactional
public class OAuth2Service {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2Service.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenService tokenService;

    /**
     * Processa o registro/login de um usuário via OAuth2
     * Se o usuário não existir, cria um novo com role USUARIO
     * Se existir, retorna os dados existentes
     */
    public OAuth2UserInfo processOAuth2User(String provider, Map<String, Object> attributes) {
        try {
            logger.info("=== INICIANDO PROCESSAMENTO OAUTH2 ===");
            logger.info("Provedor: {}", provider);
            logger.debug("Atributos completos recebidos: {}", attributes);
            
            SocialProvider socialProvider = SocialProvider.fromString(provider);
            TipoCadastro tipoCadastro = getTipoCadastroFromProvider(socialProvider);
            
            OAuth2UserInfo userInfo = extractUserInfo(socialProvider, attributes);
            logger.info("Informações extraídas: Nome='{}', Email='{}', Provider='{}'", 
                userInfo.getName(), userInfo.getEmail(), userInfo.getProvider());
            
            Optional<Usuario> existingUser = usuarioRepository.findByEmail(userInfo.getEmail());
            
            if (existingUser.isPresent()) {
                Usuario usuario = existingUser.get();
                logger.info("✅ Usuário existente encontrado: ID={}, Nome='{}', Email='{}', Tipo='{}'", 
                    usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getTipoCadastro());
                
                // Verifica se há conflito de tipo de cadastro
                if (usuario.isNormalUser() && tipoCadastro.isSocial()) {
                    logger.info("🔄 VINCULANDO CONTA: Email '{}' já cadastrado como NORMAL, vinculando com conta social", userInfo.getEmail());
                    
                    // Vincula a conta social com a conta tradicional existente
                    return vincularContaSocial(usuario, userInfo, tipoCadastro);
                }
                
                if (usuario.isSocialUser() && tipoCadastro.isSocial()) {
                    // Usuário social existente, atualiza informações se necessário
                    updateExistingSocialUser(usuario, userInfo);
                    userInfo.setId(usuario.getId().toString());
                    userInfo.setNeedsPassword(!usuario.hasPassword());
                    userInfo.setAccountLinked(true);
                    logger.info("✅ Usuário social atualizado com sucesso: ID={}", usuario.getId());
                    return userInfo;
                }
                
                // Usuário normal existente, permite login social e vincula contas
                updateExistingUser(usuario, userInfo);
                userInfo.setId(usuario.getId().toString());
                userInfo.setNeedsPassword(false);
                userInfo.setAccountLinked(true);
                logger.info("✅ Usuário OAuth2 processado com sucesso (existente): ID={}", usuario.getId());
                return userInfo;
                
            } else {
                logger.info("🆕 Usuário não encontrado, criando novo usuário OAuth2: {}", userInfo.getEmail());
                Usuario newUser = createNewOAuth2User(userInfo, tipoCadastro);
                
                if (newUser.getId() != null) {
                    userInfo.setId(newUser.getId().toString());
                    userInfo.setNeedsPassword(true); // Usuário social sempre precisa definir senha
                    userInfo.setAccountLinked(false); // Nova conta
                    
                    // Garantir que o usuário não possa fazer login sem definir senha
                    newUser.setRequirePasswordChange(true);
                    logger.info("✅ NOVO USUÁRIO OAUTH2 CRIADO COM SUCESSO: ID={}, Nome='{}', Email='{}', Role='{}', Tipo='{}'", 
                        newUser.getId(), newUser.getNome(), newUser.getEmail(), newUser.getRole(), newUser.getTipoCadastro());
                    
                    Optional<Usuario> savedUser = usuarioRepository.findByEmail(userInfo.getEmail());
                    if (savedUser.isPresent()) {
                        logger.info("✅ Confirmação: Usuário salvo no banco - ID={}", savedUser.get().getId());
                    } else {
                        logger.error("❌ ERRO: Usuário não foi encontrado no banco após criação!");
                    }
                } else {
                    logger.error("❌ ERRO: Usuário criado mas ID é nulo!");
                }
                
                return userInfo;
            }
            
        } catch (Exception e) {
            logger.error("❌ ERRO CRÍTICO ao processar usuário OAuth2: {}", e.getMessage(), e);
            throw new RuntimeException("Erro ao processar usuário OAuth2: " + e.getMessage(), e);
        }
    }

    /**
     * Converte o provedor social para o tipo de cadastro correspondente
     */
    private TipoCadastro getTipoCadastroFromProvider(SocialProvider provider) {
        switch (provider) {
            case GOOGLE:
                return TipoCadastro.SOCIAL_GOOGLE;
            case FACEBOOK:
                return TipoCadastro.SOCIAL_FACEBOOK;
            default:
                return TipoCadastro.NORMAL;
        }
    }

    /**
     * Atualiza informações de um usuário existente se necessário
     */
    private void updateExistingUser(Usuario usuario, OAuth2UserInfo userInfo) {
        boolean updated = false;
        
        // Atualiza nome se for diferente
        if (!usuario.getNome().equals(userInfo.getName())) {
            logger.info("🔄 Atualizando nome do usuário de '{}' para '{}'", usuario.getNome(), userInfo.getName());
            usuario.setNome(userInfo.getName());
            updated = true;
        }
        
        // Aqui você pode adicionar mais campos para atualizar se necessário
        // Por exemplo, foto de perfil, etc.
        
        if (updated) {
            try {
                Usuario savedUser = usuarioRepository.save(usuario);
                logger.info("✅ Usuário atualizado com sucesso: ID={}, Nome='{}'", savedUser.getId(), savedUser.getNome());
            } catch (Exception e) {
                logger.error("❌ Erro ao atualizar usuário: {}", e.getMessage(), e);
            }
        } else {
            logger.debug("ℹ️ Nenhuma atualização necessária para o usuário ID={}", usuario.getId());
        }
    }

    private void updateExistingSocialUser(Usuario usuario, OAuth2UserInfo userInfo) {
        boolean updated = false;
        
        if (!usuario.getNome().equals(userInfo.getName())) {
            logger.info("🔄 Atualizando nome do usuário social de '{}' para '{}'", usuario.getNome(), userInfo.getName());
            usuario.setNome(userInfo.getName());
            updated = true;
        }
        
        if (updated) {
            try {
                Usuario savedUser = usuarioRepository.save(usuario);
                logger.info("✅ Usuário social atualizado com sucesso: ID={}, Nome='{}'", savedUser.getId(), savedUser.getNome());
            } catch (Exception e) {
                logger.error("❌ Erro ao atualizar usuário social: {}", e.getMessage(), e);
            }
        } else {
            logger.debug("ℹ️ Nenhuma atualização necessária para o usuário social ID={}", usuario.getId());
        }
    }

    /**
     * Extrai informações do usuário baseado no provedor OAuth2
     */
    private OAuth2UserInfo extractUserInfo(SocialProvider provider, Map<String, Object> attributes) {
        String id = null;
        String name = null;
        String email = null;
        String imageUrl = null;

        switch (provider) {
            case GOOGLE:
                id = (String) attributes.get("sub");
                name = (String) attributes.get("name");
                email = (String) attributes.get("email");
                imageUrl = (String) attributes.get("picture");
                
                // Log detalhado dos dados do Google
                logger.info("🔍 Extraindo dados do Google:");
                logger.info("  - sub: {}", id);
                logger.info("  - name: {}", name);
                logger.info("  - email: {}", email);
                logger.info("  - picture: {}", imageUrl);
                break;
                
            case FACEBOOK:
                id = (String) attributes.get("id");
                name = (String) attributes.get("name");
                email = (String) attributes.get("email");
                
                // Facebook pode retornar picture como um objeto
                if (attributes.get("picture") instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> picture = (Map<String, Object>) attributes.get("picture");
                    if (picture.get("data") instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> data = (Map<String, Object>) picture.get("data");
                        imageUrl = (String) data.get("url");
                    }
                }
                
                logger.info("🔍 Extraindo dados do Facebook:");
                logger.info("  - id: {}", id);
                logger.info("  - name: {}", name);
                logger.info("  - email: {}", email);
                logger.info("  - picture: {}", imageUrl);
                break;
                
            default:
                throw new IllegalArgumentException("Provedor OAuth2 não suportado: " + provider);
        }

        // Validações básicas
        if (email == null || email.trim().isEmpty()) {
            logger.error("❌ Email não pode ser nulo ou vazio para usuários OAuth2");
            throw new RuntimeException("Email não pode ser nulo ou vazio para usuários OAuth2");
        }
        
        if (name == null || name.trim().isEmpty()) {
            name = email.split("@")[0]; // Usa parte do email como nome se não houver nome
            logger.warn("⚠️ Nome não fornecido pelo provedor OAuth2, usando email como nome: '{}'", name);
        }

        // Log final das informações extraídas
        logger.info("📋 Informações finais extraídas:");
        logger.info("  - ID: {}", id);
        logger.info("  - Nome: {}", name);
        logger.info("  - Email: {}", email);
        logger.info("  - Provider: {}", provider.getProviderType());

        return new OAuth2UserInfo(id, name, email, imageUrl, provider.getProviderType(), attributes);
    }

    /**
     * Cria um novo usuário no sistema baseado nas informações OAuth2
     */
    private Usuario createNewOAuth2User(OAuth2UserInfo userInfo, TipoCadastro tipoCadastro) {
        try {
            logger.info("🏗️ Criando novo usuário OAuth2 com tipo: {}", tipoCadastro);
            
            // Para usuários sociais, a senha é null inicialmente
            String encodedPassword = null;
            
            Usuario newUser = new Usuario(
                userInfo.getName(),
                userInfo.getEmail(),
                encodedPassword,
                StatusRole.USUARIO,
                tipoCadastro
            );
            
            // Marca que o usuário precisa definir senha
            newUser.setRequirePasswordChange(true);
            
            logger.info("💾 Salvando usuário no banco de dados...");
            Usuario savedUser = usuarioRepository.save(newUser);
            
            // Configura o userInfo para indicar que precisa definir senha
            userInfo.setNeedsPassword(true);
            
            logger.info("✅ Usuário salvo com sucesso no banco: ID={}", savedUser.getId());
            
            // Validação adicional
            if (savedUser.getId() == null) {
                logger.error("❌ ERRO: Usuário salvo mas ID é nulo!");
                throw new RuntimeException("Erro ao salvar usuário OAuth2: ID nulo");
            }
            
            return savedUser;
            
        } catch (Exception e) {
            logger.error("❌ ERRO ao criar usuário OAuth2: {}", e.getMessage(), e);
            throw new RuntimeException("Erro ao criar usuário OAuth2: " + e.getMessage(), e);
        }
    }

    /**
     * Vincula uma conta social com uma conta tradicional existente
     */
    private OAuth2UserInfo vincularContaSocial(Usuario usuarioExistente, OAuth2UserInfo userInfo, TipoCadastro tipoCadastro) {
        try {
            logger.info("🔄 Iniciando vinculação de conta social para usuário ID={}", usuarioExistente.getId());
            
            // Atualiza informações do usuário existente
            boolean updated = false;
            
            // Atualiza nome se for diferente
            if (!usuarioExistente.getNome().equals(userInfo.getName())) {
                logger.info("🔄 Atualizando nome de '{}' para '{}'", usuarioExistente.getNome(), userInfo.getName());
                usuarioExistente.setNome(userInfo.getName());
                updated = true;
            }
            
            // Adiciona o tipo de cadastro social (mantém o NORMAL também)
            // Aqui você pode implementar uma lógica mais complexa se quiser rastrear múltiplos provedores
            if (usuarioExistente.getTipoCadastro() == TipoCadastro.NORMAL) {
                // Para simplificar, vamos manter como NORMAL mas adicionar um campo de informação
                // Em uma implementação mais robusta, você poderia criar uma tabela de relacionamento
                logger.info("ℹ️ Usuário mantém tipo NORMAL, mas está vinculado ao {}", tipoCadastro);
            }
            
            if (updated) {
                try {
                    Usuario savedUser = usuarioRepository.save(usuarioExistente);
                    logger.info("✅ Usuário atualizado durante vinculação: ID={}", savedUser.getId());
                } catch (Exception e) {
                    logger.error("❌ Erro ao atualizar usuário durante vinculação: {}", e.getMessage(), e);
                }
            }
            
            // Configura o userInfo para indicar que é uma conta vinculada
            userInfo.setId(usuarioExistente.getId().toString());
            userInfo.setNeedsPassword(false); // Usuário já tem senha da conta tradicional
            userInfo.setAccountLinked(true);
            
            logger.info("✅ Conta social vinculada com sucesso ao usuário ID={}", usuarioExistente.getId());
            return userInfo;
            
        } catch (Exception e) {
            logger.error("❌ Erro ao vincular conta social: {}", e.getMessage(), e);
            throw new RuntimeException("Erro ao vincular conta social: " + e.getMessage(), e);
        }
    }

    /**
     * Gera um token JWT para o usuário OAuth2
     */
    public String generateOAuth2Token(OAuth2UserInfo userInfo) {
        try {
            logger.info("🔑 Gerando token JWT para usuário OAuth2: {}", userInfo.getEmail());
            
            // Busca o usuário no banco para obter as informações completas
            Optional<Usuario> usuario = usuarioRepository.findByEmail(userInfo.getEmail());
            if (usuario.isPresent()) {
                String token = tokenService.gerarToken(usuario.get());
                logger.info("✅ Token JWT gerado com sucesso para usuário: ID={}", usuario.get().getId());
                return token;
            } else {
                logger.error("❌ Usuário não encontrado no banco para geração de token: {}", userInfo.getEmail());
                throw new UsernameNotFoundException("Usuário não encontrado: " + userInfo.getEmail());
            }
        } catch (Exception e) {
            logger.error("❌ Erro ao gerar token JWT: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Verifica se um usuário existe e retorna informações sobre o tipo de cadastro
     */
    public Map<String, Object> checkUserExists(String email) {
        try {
            logger.info("🔍 Verificando existência e tipo de cadastro para: {}", email);
            
            Optional<Usuario> usuario = usuarioRepository.findByEmail(email);
            Map<String, Object> result = new HashMap<>();
            
            if (usuario.isPresent()) {
                Usuario user = usuario.get();
                result.put("exists", true);
                result.put("id", user.getId());
                result.put("nome", user.getNome());
                result.put("tipoCadastro", user.getTipoCadastro());
                result.put("hasPassword", user.hasPassword());
                result.put("isSocial", user.isSocialUser());
                result.put("isNormal", user.isNormalUser());
                
                logger.info("✅ Usuário encontrado: ID={}, Tipo='{}', TemSenha={}", 
                    user.getId(), user.getTipoCadastro(), user.hasPassword());
            } else {
                result.put("exists", false);
                logger.info("ℹ️ Usuário não encontrado para email: {}", email);
            }
            
            return result;
        } catch (Exception e) {
            logger.error("❌ Erro ao verificar usuário: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Erro ao verificar usuário: " + e.getMessage());
            return error;
        }
    }

    /**
     * Verifica se um usuário existe pelo email
     */
    public boolean userExists(String email) {
        try {
            boolean exists = usuarioRepository.findByEmail(email).isPresent();
            logger.debug("🔍 Verificação de existência do usuário '{}': {}", email, exists);
            return exists;
        } catch (Exception e) {
            logger.error("❌ Erro ao verificar existência do usuário: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Obtém informações detalhadas de um usuário pelo email
     */
    public Optional<Usuario> getUserByEmail(String email) {
        try {
            Optional<Usuario> usuario = usuarioRepository.findByEmail(email);
            if (usuario.isPresent()) {
                logger.debug("👤 Usuário encontrado: ID={}, Nome='{}', Role='{}', Tipo='{}'", 
                    usuario.get().getId(), usuario.get().getNome(), usuario.get().getRole(), usuario.get().getTipoCadastro());
            } else {
                logger.debug("👤 Usuário não encontrado para email: {}", email);
            }
            return usuario;
        } catch (Exception e) {
            logger.error("❌ Erro ao buscar usuário por email: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }
}
