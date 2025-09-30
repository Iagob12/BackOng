package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.UsuarioDTO;
import com.ong.backend.utils.SecurityUtils;
import com.ong.backend.utils.ValidationUtils;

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
        if (ValidationUtils.validateRequiredField(usuario.getNome(), "nome", errors, 
                "usuario.nome.required", "Nome é obrigatório")) {
            ValidationUtils.validateMinLength(usuario.getNome(), 3, "nome", errors, 
                    "usuario.nome.tooShort", "Nome deve ter pelo menos 3 caracteres");
            ValidationUtils.validateMaxLength(usuario.getNome(), 100, "nome", errors, 
                    "usuario.nome.tooLong", "Nome deve ter no máximo 100 caracteres");
            
            if (!SecurityUtils.isValidName(usuario.getNome())) {
                errors.rejectValue("nome", "usuario.nome.invalid", 
                        "Nome deve conter apenas letras, espaços e caracteres especiais limitados");
            }
        }
        
        // Validação do email
        if (ValidationUtils.validateRequiredField(usuario.getEmail(), "email", errors, 
                "usuario.email.required", "Email é obrigatório")) {
            if (!SecurityUtils.isValidEmail(usuario.getEmail())) {
                errors.rejectValue("email", "usuario.email.invalid", "Email inválido");
            }
        }
        
        // Validação da senha (apenas para novos usuários ou alteração de senha)
        if (usuario.getId() == null || usuario.getSenha() != null) {
            if (ValidationUtils.validateRequiredField(usuario.getSenha(), "senha", errors, 
                    "usuario.senha.required", "Senha é obrigatória")) {
                ValidationUtils.validateMinLength(usuario.getSenha(), 6, "senha", errors, 
                        "usuario.senha.tooShort", "Senha deve ter pelo menos 6 caracteres");
                ValidationUtils.validateMaxLength(usuario.getSenha(), 100, "senha", errors, 
                        "usuario.senha.tooLong", "Senha deve ter no máximo 100 caracteres");
                
                if (!SecurityUtils.isStrongPassword(usuario.getSenha())) {
                    errors.rejectValue("senha", "usuario.senha.weak", 
                            "A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial");
                }
            }
        }
        
        logger.debug("Validação de usuário concluída. Erros: {}", errors.hasErrors());
    }
}
