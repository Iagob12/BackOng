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

import com.ong.backend.dto.CompletarCadastroDTO;
import com.ong.backend.dto.VincularContaDTO;
import com.ong.backend.entities.Usuario;
import com.ong.backend.enums.TipoCadastro;
import com.ong.backend.repositories.UsuarioRepository;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controller para vincular contas sociais com contas tradicionais
 */
@RestController
@RequestMapping("/vincular-conta")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://localhost:3001"})
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class VincularContaController {

    private static final Logger logger = LoggerFactory.getLogger(VincularContaController.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Endpoint para vincular conta social com conta tradicional existente
     */
    @PostMapping
    public ResponseEntity<?> vincularConta(@Valid @RequestBody CompletarCadastroDTO dto) {
        try {
            logger.info("🔄 Iniciando vinculação de conta para email: {}", dto.getEmail());

            // Valida se as senhas coincidem
            if (!dto.senhasCoincidem()) {
                logger.warn("⚠️ Senhas não coincidem para email: {}", dto.getEmail());
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("As senhas não coincidem"));
            }

            // Busca o usuário no banco
            Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(dto.getEmail());
            if (!usuarioOpt.isPresent()) {
                logger.warn("⚠️ Usuário não encontrado para email: {}", dto.getEmail());
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Usuário não encontrado"));
            }

            Usuario usuario = usuarioOpt.get();

            // Verifica se é um usuário social
            if (!usuario.isSocialUser()) {
                logger.warn("⚠️ Tentativa de vincular conta para usuário não social: {}", dto.getEmail());
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Este usuário não é um usuário social"));
            }

            // Verifica se já tem senha
            if (usuario.hasPassword()) {
                logger.info("ℹ️ Usuário social já tem senha definida: {}", dto.getEmail());
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Este usuário já possui senha definida"));
            }

            // Criptografa e salva a nova senha
            String senhaCriptografada = passwordEncoder.encode(dto.getSenha());
            usuario.setSenha(senhaCriptografada);

            // Salva no banco
            Usuario usuarioSalvo = usuarioRepository.save(usuario);
            logger.info("✅ Conta vinculada com sucesso para usuário social: ID={}, Email={}", 
                usuarioSalvo.getId(), usuarioSalvo.getEmail());

            // Retorna sucesso
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Conta vinculada com sucesso");
            response.put("usuario", Map.of(
                "id", usuarioSalvo.getId(),
                "nome", usuarioSalvo.getNome(),
                "email", usuarioSalvo.getEmail(),
                "tipoCadastro", usuarioSalvo.getTipoCadastro()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("❌ Erro ao vincular conta: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erro interno do servidor: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para verificar se uma conta pode ser vinculada
     */
    @PostMapping("/verificar")
    public ResponseEntity<?> verificarVinculacao(@Valid @RequestBody VincularContaDTO dto) {
        try {
            String email = dto.getEmail();
            logger.info("🔍 Verificando possibilidade de vinculação para: {}", email);

            Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
            if (!usuarioOpt.isPresent()) {
                return ResponseEntity.badRequest()
                    .body(createErrorResponse("Usuário não encontrado"));
            }

            Usuario usuario = usuarioOpt.get();
            Map<String, Object> response = new HashMap<>();

            if (usuario.isSocialUser() && !usuario.hasPassword()) {
                response.put("canLink", true);
                response.put("message", "Conta social pode ser vinculada definindo uma senha");
                response.put("usuario", Map.of(
                    "id", usuario.getId(),
                    "nome", usuario.getNome(),
                    "email", usuario.getEmail(),
                    "tipoCadastro", usuario.getTipoCadastro()
                ));
            } else if (usuario.isSocialUser() && usuario.hasPassword()) {
                response.put("canLink", false);
                response.put("message", "Conta social já está vinculada");
            } else {
                response.put("canLink", false);
                response.put("message", "Este usuário não é um usuário social");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("❌ Erro ao verificar vinculação: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erro interno do servidor"));
        }
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        return error;
    }
}
