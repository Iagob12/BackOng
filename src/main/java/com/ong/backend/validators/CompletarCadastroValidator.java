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
        if (ValidationUtils.validateRequiredField(cadastro.getEmail(), "email", errors, 
                "cadastro.email.required", "Email é obrigatório")) {
            if (!SecurityUtils.isValidEmail(cadastro.getEmail())) {
                errors.rejectValue("email", "cadastro.email.invalid", "Email inválido");
            }
        }
        
        // Validação da senha
        if (ValidationUtils.validateRequiredField(cadastro.getSenha(), "senha", errors, 
                "cadastro.senha.required", "Senha é obrigatória")) {
            ValidationUtils.validateMinLength(cadastro.getSenha(), 6, "senha", errors, 
                    "cadastro.senha.tooShort", "Senha deve ter pelo menos 6 caracteres");
            
            if (!SecurityUtils.isStrongPassword(cadastro.getSenha())) {
                errors.rejectValue("senha", "cadastro.senha.weak", 
                        "A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial");
            }
        }
        
        // Validação da confirmação de senha
        if (ValidationUtils.validateRequiredField(cadastro.getConfirmarSenha(), "confirmarSenha", errors, 
                "cadastro.confirmarSenha.required", "Confirmação de senha é obrigatória")) {
            ValidationUtils.validateFieldsMatch(cadastro.getSenha(), cadastro.getConfirmarSenha(), 
                    "confirmarSenha", errors, "cadastro.confirmarSenha.mismatch", "As senhas não conferem");
        }
        
        logger.debug("Validação de completar cadastro concluída. Erros: {}", errors.hasErrors());
    }
}
