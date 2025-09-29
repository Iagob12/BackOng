package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.CompletarCadastroDTO;
import com.ong.backend.utils.SecurityUtils;

/**
 * Validador personalizado para completar cadastro
 */
@Component
public class CompletarCadastroValidator implements Validator {

    private static final Logger logger = LoggerFactory.getLogger(CompletarCadastroValidator.class);
    
    @Override
    public boolean supports(Class<?> clazz) {
        return CompletarCadastroDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        CompletarCadastroDTO cadastro = (CompletarCadastroDTO) target;
        
        logger.debug("Validando completar cadastro para: {}", cadastro.getEmail());
        
        // Validação do email
        if (cadastro.getEmail() == null || cadastro.getEmail().trim().isEmpty()) {
            errors.rejectValue("email", "cadastro.email.required", "Email é obrigatório");
        } else if (!SecurityUtils.isValidEmail(cadastro.getEmail())) {
            errors.rejectValue("email", "cadastro.email.invalid", "Email inválido");
        }
        
        // Validação da senha
        if (cadastro.getSenha() == null || cadastro.getSenha().trim().isEmpty()) {
            errors.rejectValue("senha", "cadastro.senha.required", "Senha é obrigatória");
        } else if (cadastro.getSenha().length() < 6) {
            errors.rejectValue("senha", "cadastro.senha.tooShort", "Senha deve ter pelo menos 6 caracteres");
        } else if (!SecurityUtils.isStrongPassword(cadastro.getSenha())) {
            errors.rejectValue("senha", "cadastro.senha.weak", 
                    "A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial");
        }
        
        // Validação da confirmação de senha
        if (cadastro.getConfirmarSenha() == null || cadastro.getConfirmarSenha().trim().isEmpty()) {
            errors.rejectValue("confirmarSenha", "cadastro.confirmarSenha.required", "Confirmação de senha é obrigatória");
        } else if (!cadastro.getSenha().equals(cadastro.getConfirmarSenha())) {
            errors.rejectValue("confirmarSenha", "cadastro.confirmarSenha.mismatch", "As senhas não conferem");
        }
        
        logger.debug("Validação de completar cadastro concluída. Erros: {}", errors.hasErrors());
    }
}
