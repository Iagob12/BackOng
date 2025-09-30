package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.DoacaoDTO;
import com.ong.backend.utils.ValidationUtils;

/**
 * Validador personalizado para doações
 */
@Component
public class DoacaoValidator implements Validator {

    private static final Logger logger = LoggerFactory.getLogger(DoacaoValidator.class);
    
    @Override
    public boolean supports(Class<?> clazz) {
        return DoacaoDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        DoacaoDTO doacao = (DoacaoDTO) target;
        
        logger.debug("Validando doação: {}", doacao);
        
        // Validação do usuário
        ValidationUtils.validateRequiredNumber(doacao.getIdUsuario(), "idUsuario", errors,
                "doacao.idUsuario.required", "ID do usuário é obrigatório");
        
        // Validação do tipo de doação
        if (ValidationUtils.validateRequiredField(doacao.getTipoDoacao(), "tipoDoacao", errors,
                "doacao.tipoDoacao.required", "Tipo de doação é obrigatório")) {
            if (!doacao.getTipoDoacao().matches("^[A-Za-z\\s]+$")) {
                errors.rejectValue("tipoDoacao", "doacao.tipoDoacao.invalid", 
                        "Tipo de doação deve conter apenas letras e espaços");
            }
        }
        
        // Validação do valor
        ValidationUtils.validateMinValue(doacao.getValor(), 0.01f, "valor", errors,
                "doacao.valor.invalid", "Valor deve ser maior que zero");
        
        // Validação adicional para valores muito altos (possível erro de digitação ou fraude)
        ValidationUtils.validateMaxValue(doacao.getValor(), 100000f, "valor", errors,
                "doacao.valor.tooHigh", "Valor muito alto. Para doações acima de R$ 100.000, entre em contato com a administração");
        
        logger.debug("Validação de doação concluída. Erros: {}", errors.hasErrors());
    }
}
