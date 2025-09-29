package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.ParticipacaoEventoDTO;

/**
 * Validador personalizado para participação em eventos
 */
@Component
public class ParticipacaoEventoValidator implements Validator {

    private static final Logger logger = LoggerFactory.getLogger(ParticipacaoEventoValidator.class);
    
    @Override
    public boolean supports(Class<?> clazz) {
        return ParticipacaoEventoDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        ParticipacaoEventoDTO participacao = (ParticipacaoEventoDTO) target;
        
        logger.debug("Validando participação em evento: {}", participacao);
        
        // Validação do usuário
        if (participacao.getIdUsuario() == null) {
            errors.rejectValue("idUsuario", "participacao.idUsuario.required", "ID do usuário é obrigatório");
        }
        
        // Validação do evento
        if (participacao.getIdEvento() == null) {
            errors.rejectValue("idEvento", "participacao.idEvento.required", "ID do evento é obrigatório");
        }
        
        // Validação da data (opcional, pois pode ser definida pelo sistema)
        if (participacao.getData() == null) {
            logger.debug("Data não fornecida, será definida pelo sistema");
        }
        
        logger.debug("Validação de participação em evento concluída. Erros: {}", errors.hasErrors());
    }
}
