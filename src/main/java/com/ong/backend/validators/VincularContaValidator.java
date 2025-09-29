package com.ong.backend.validators;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.VincularContaDTO;
import com.ong.backend.utils.SecurityUtils;

/**
 * Validador para o DTO de vinculação de conta
 */
@Component
public class VincularContaValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return VincularContaDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        VincularContaDTO dto = (VincularContaDTO) target;
        
        // Validação de email
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            errors.rejectValue("email", "email.required", "Email é obrigatório");
        } else if (!SecurityUtils.isValidEmail(dto.getEmail())) {
            errors.rejectValue("email", "email.invalid", "Email inválido");
        }
    }
}
