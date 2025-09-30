package com.ong.backend.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ong.backend.utils.SecurityUtils;
import com.ong.backend.dto.LoginDTO;
import com.ong.backend.dto.UsuarioDTO;
import com.ong.backend.entities.StatusRole;
import com.ong.backend.entities.Usuario;
import com.ong.backend.enums.TipoCadastro;
import com.ong.backend.repositories.UsuarioRepository;
import com.ong.backend.services.TokenService;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://localhost:3001"})
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private TokenService tokenService;

    @PostMapping(value = "/register")
    public ResponseEntity<?> register(@Valid @RequestBody UsuarioDTO dto) {
        try {
            logger.info("🔄 Iniciando cadastro tradicional para email: {}", dto.getEmail());

            // As validações básicas agora são feitas automaticamente pelas anotações @Valid
            // Validações adicionais de segurança
            
            // Validação de força da senha
            if (dto.getSenha() != null && !SecurityUtils.isStrongPassword(dto.getSenha())) {
                logger.warn("⚠️ Tentativa de cadastro com senha fraca para email: {}", dto.getEmail());
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial"));
            }
            
            // Sanitização dos dados de entrada
            if (dto.getNome() != null) {
                dto.setNome(SecurityUtils.sanitizeInput(dto.getNome().trim()));
            }
            
            if (dto.getEmail() != null) {
                dto.setEmail(dto.getEmail().trim().toLowerCase());
            }

            // Verifica se o usuário já existe
            Optional<Usuario> existingUser = usuarioRepository.findByEmail(dto.getEmail());
            if (existingUser.isPresent()) {
                Usuario existing = existingUser.get();
                logger.warn("⚠️ Tentativa de cadastro com email já existente: {} (Tipo: {})", 
                    dto.getEmail(), existing.getTipoCadastro());

                // Se for um usuário social, oferece opção de vincular contas
                if (existing.isSocialUser()) {
                    String message = "Este email já está cadastrado via " + 
                        (existing.getTipoCadastro() == TipoCadastro.SOCIAL_GOOGLE ? "Google" : "Facebook") + 
                        ". Você pode vincular sua conta social ou usar outro email.";
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", message);
                    response.put("canLinkAccount", true);
                    response.put("existingUser", Map.of(
                        "id", existing.getId(),
                        "nome", existing.getNome(),
                        "email", existing.getEmail(),
                        "tipoCadastro", existing.getTipoCadastro()
                    ));
                    
                    return ResponseEntity.badRequest().body(response);
                }

                // Se for um usuário normal, impede duplicação
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Usuário já existe com este email"));
            }

            // Define role padrão se não especificado
            if (dto.getRole() == null) {
                dto.setRole(StatusRole.USUARIO);
            }

            // Define tipo de cadastro como NORMAL
            dto.setTipoCadastro(TipoCadastro.NORMAL);

            // Cria o usuário
            Usuario usuario = new Usuario(
                dto.getNome().trim(),
                dto.getEmail().trim().toLowerCase(),
                encoder.encode(dto.getSenha()),
                dto.getRole(),
                TipoCadastro.NORMAL
            );

            // Salva no banco
            Usuario savedUser = usuarioRepository.save(usuario);
            logger.info("✅ Usuário tradicional cadastrado com sucesso: ID={}, Email={}, Tipo={}", 
                savedUser.getId(), savedUser.getEmail(), savedUser.getTipoCadastro());

            return ResponseEntity.ok(createSuccessResponse("Usuário cadastrado com sucesso", savedUser));

        } catch (Exception e) {
            logger.error("❌ Erro ao cadastrar usuário: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erro interno do servidor: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto) {
        try {
            logger.info("🔄 Iniciando login tradicional para email: {}", dto.getEmail());

            // As validações básicas agora são feitas automaticamente pelas anotações @Valid
            
            // Sanitização dos dados de entrada
            if (dto.getEmail() != null) {
                dto.setEmail(dto.getEmail().trim().toLowerCase());
            }
            
            // Implementação de proteção contra ataques de força bruta
            // Aqui poderia ser implementado um mecanismo de limitação de tentativas de login

            // Verifica se o usuário existe
            Optional<Usuario> existingUser = usuarioRepository.findByEmail(dto.getEmail().trim().toLowerCase());
            if (!existingUser.isPresent()) {
                logger.warn("⚠️ Tentativa de login com usuário inexistente: {}", dto.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Usuário não cadastrado. Por favor, registre-se antes de fazer login."));
            }
            
            // Verifica se o usuário está ativo
            Usuario usuario = existingUser.get();
            if (!usuario.isAtivo()) {
                logger.warn("⚠️ Tentativa de login com usuário inativo: {}", dto.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Conta desativada. Entre em contato com o administrador."));
            }

            // Já temos o usuário da verificação anterior
            
            // Se for um usuário social sem senha, oferece opção de completar cadastro
            if (usuario.isSocialUser() && !usuario.hasPassword()) {
                String message = "Este email está cadastrado via " + 
                    (usuario.getTipoCadastro() == TipoCadastro.SOCIAL_GOOGLE ? "Google" : "Facebook") + 
                    ". Complete seu cadastro definindo uma senha ou faça login social.";
                
                logger.warn("⚠️ Tentativa de login tradicional para usuário social sem senha: {}", dto.getEmail());
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", message);
                response.put("needsPasswordSetup", true);
                response.put("usuario", Map.of(
                    "id", usuario.getId(),
                    "nome", usuario.getNome(),
                    "email", usuario.getEmail(),
                    "tipoCadastro", usuario.getTipoCadastro()
                ));
                
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // Verifica se o usuário precisa trocar a senha
            if (usuario.isRequirePasswordChange()) {
                logger.warn("⚠️ Usuário precisa trocar a senha: {}", dto.getEmail());
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", "É necessário definir uma senha para sua conta.");
                response.put("needsPasswordSetup", true);
                response.put("usuario", Map.of(
                    "id", usuario.getId(),
                    "nome", usuario.getNome(),
                    "email", usuario.getEmail(),
                    "tipoCadastro", usuario.getTipoCadastro()
                ));
                
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // Tenta autenticar
            UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(dto.getEmail().trim().toLowerCase(), dto.getSenha());

            Authentication auth = authenticationManager.authenticate(authToken);

            // Gera o token
            String token = tokenService.gerarToken(usuario);
            logger.info("✅ Login tradicional realizado com sucesso: ID={}, Email={}", 
                usuario.getId(), usuario.getEmail());

            return ResponseEntity.ok(createLoginResponse(token, usuario));

        } catch (Exception e) {
            logger.error("❌ Erro no login tradicional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(createErrorResponse("Credenciais inválidas"));
        }
    }

    // O handler para erros de JSON mal formatado foi movido para ValidationConfig
    // para centralizar o tratamento de exceções

    // Classes auxiliares internas

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public static class SuccessResponse {
        private String message;

        public SuccessResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public static class LoginResponse {
        private String token;
        private String email;
        private String role;
        private String nome;
        private String tipoCadastro;

        public LoginResponse(String token, String email, String role, String nome, String tipoCadastro) {
            this.token = token;
            this.email = email;
            this.role = role;
            this.nome = nome;
            this.tipoCadastro = tipoCadastro;
        }

        public String getToken() {
            return token;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }

        public String getNome() {
            return nome;
        }

        public String getTipoCadastro() {
            return tipoCadastro;
        }
    }

    // Métodos auxiliares

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        return error;
    }

    private Map<String, Object> createSuccessResponse(String message, Usuario usuario) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("usuario", Map.of(
            "id", usuario.getId(),
            "nome", usuario.getNome(),
            "email", usuario.getEmail(),
            "role", usuario.getRole(),
            "tipoCadastro", usuario.getTipoCadastro()
        ));
        return response;
    }
    
    // Os métodos isStrongPassword e sanitizeInput foram movidos para a classe SecurityUtils

    private LoginResponse createLoginResponse(String token, Usuario usuario) {
        return new LoginResponse(
            token,
            usuario.getEmail(),
            usuario.getRole().name(),
            usuario.getNome(),
            usuario.getTipoCadastro().getValor()
        );
    }
}

