package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.DoacaoDTO;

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
        if (doacao.getIdUsuario() == null) {
            errors.rejectValue("idUsuario", "doacao.idUsuario.required", "ID do usuário é obrigatório");
        }
        
        // Validação do tipo de doação
        if (doacao.getTipoDoacao() == null || doacao.getTipoDoacao().trim().isEmpty()) {
            errors.rejectValue("tipoDoacao", "doacao.tipoDoacao.required", "Tipo de doação é obrigatório");
        } else if (!doacao.getTipoDoacao().matches("^[A-Za-z\\s]+$")) {
            errors.rejectValue("tipoDoacao", "doacao.tipoDoacao.invalid", 
                    "Tipo de doação deve conter apenas letras e espaços");
        }
        
        // Validação do valor
        if (doacao.getValor() <= 0) {
            errors.rejectValue("valor", "doacao.valor.invalid", "Valor deve ser maior que zero");
        }
        
        // Validação adicional para valores muito altos (possível erro de digitação ou fraude)
        if (doacao.getValor() > 100000) {
            errors.rejectValue("valor", "doacao.valor.tooHigh", 
                    "Valor muito alto. Para doações acima de R$ 100.000, entre em contato com a administração");
        }
        
        logger.debug("Validação de doação concluída. Erros: {}", errors.hasErrors());
    }
}
