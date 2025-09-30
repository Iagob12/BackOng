package com.ong.backend.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ong.backend.utils.SecurityUtils;
import com.ong.backend.dto.CompletarCadastroDTO;
import com.ong.backend.entities.Usuario;
import com.ong.backend.repositories.UsuarioRepository;
import com.ong.backend.validators.CompletarCadastroValidator;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/completar-cadastro")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://localhost:3001"})
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class CompletarCadastroController {

    private static final Logger logger = LoggerFactory.getLogger(CompletarCadastroController.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/definir-senha")
    public ResponseEntity<?> definirSenha(@Valid @RequestBody CompletarCadastroDTO dto) {
        try {
            logger.info("🔄 Iniciando definição de senha para usuário OAuth2: {}", dto.getEmail());
            
            // Sanitização do email
            String email = dto.getEmail().trim().toLowerCase();
            dto.setEmail(email);

            // Busca o usuário
            Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
            if (!usuarioOpt.isPresent()) {
                logger.warn("⚠️ Tentativa de definir senha para usuário inexistente: {}", email);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("Usuário não encontrado"));
            }

            Usuario usuario = usuarioOpt.get();

            // Verifica se é um usuário social
            if (!usuario.isSocialUser()) {
                logger.warn("⚠️ Tentativa de definir senha para usuário não-social: {}", email);
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Este usuário não é um usuário social"));
            }

            // Verifica se já tem senha
            if (usuario.hasPassword()) {
                logger.warn("⚠️ Tentativa de definir senha para usuário que já tem senha: {}", email);
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Este usuário já possui uma senha definida"));
            }

            // Define a nova senha e marca que o usuário não precisa mais trocar a senha
            usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
            usuario.setRequirePasswordChange(false);
            
            // Salva no banco
            Usuario savedUser = usuarioRepository.save(usuario);
            
            logger.info("✅ Senha definida com sucesso para usuário OAuth2: ID={}, Email={}", 
                savedUser.getId(), savedUser.getEmail());

            return ResponseEntity.ok(createSuccessResponse("Senha definida com sucesso", savedUser));

        } catch (Exception e) {
            logger.error("❌ Erro ao definir senha: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erro interno do servidor: " + e.getMessage()));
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
    
    // O método isStrongPassword foi movido para a classe SecurityUtils
}
