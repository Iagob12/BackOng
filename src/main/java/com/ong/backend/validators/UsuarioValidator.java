package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.UsuarioDTO;
import com.ong.backend.utils.SecurityUtils;

/**
 * Validador personalizado para usuários
 */
@Component
public class UsuarioValidator implements Validator {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioValidator.class);
    
    @Override
    public boolean supports(Class<?> clazz) {
        return UsuarioDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        UsuarioDTO usuario = (UsuarioDTO) target;
        
        logger.debug("Validando usuário: {}", usuario.getEmail());
        
        // Validação do nome
        if (usuario.getNome() != null) {
            if (usuario.getNome().trim().isEmpty()) {
                errors.rejectValue("nome", "usuario.nome.required", "Nome é obrigatório");
            } else if (usuario.getNome().length() < 3) {
                errors.rejectValue("nome", "usuario.nome.tooShort", "Nome deve ter pelo menos 3 caracteres");
            } else if (usuario.getNome().length() > 100) {
                errors.rejectValue("nome", "usuario.nome.tooLong", "Nome deve ter no máximo 100 caracteres");
            } else if (!SecurityUtils.isValidName(usuario.getNome())) {
                errors.rejectValue("nome", "usuario.nome.invalid", 
                        "Nome deve conter apenas letras, espaços e caracteres especiais limitados");
            }
        } else {
            errors.rejectValue("nome", "usuario.nome.required", "Nome é obrigatório");
        }
        
        // Validação do email
        if (usuario.getEmail() != null) {
            if (usuario.getEmail().trim().isEmpty()) {
                errors.rejectValue("email", "usuario.email.required", "Email é obrigatório");
            } else if (!SecurityUtils.isValidEmail(usuario.getEmail())) {
                errors.rejectValue("email", "usuario.email.invalid", "Email inválido");
            }
        } else {
            errors.rejectValue("email", "usuario.email.required", "Email é obrigatório");
        }
        
        // Validação da senha (apenas para novos usuários ou alteração de senha)
        if (usuario.getId() == null || usuario.getSenha() != null) {
            if (usuario.getSenha() == null || usuario.getSenha().trim().isEmpty()) {
                errors.rejectValue("senha", "usuario.senha.required", "Senha é obrigatória");
            } else if (usuario.getSenha().length() < 6) {
                errors.rejectValue("senha", "usuario.senha.tooShort", "Senha deve ter pelo menos 6 caracteres");
            } else if (usuario.getSenha().length() > 100) {
                errors.rejectValue("senha", "usuario.senha.tooLong", "Senha deve ter no máximo 100 caracteres");
            } else if (!SecurityUtils.isStrongPassword(usuario.getSenha())) {
                errors.rejectValue("senha", "usuario.senha.weak", 
                        "A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial");
            }
        }
        
        logger.debug("Validação de usuário concluída. Erros: {}", errors.hasErrors());
    }
}
