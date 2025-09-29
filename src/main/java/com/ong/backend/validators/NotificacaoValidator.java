package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.NotificacaoDTO;

/**
 * Validador personalizado para notificações
 */
@Component
public class NotificacaoValidator implements Validator {

    private static final Logger logger = LoggerFactory.getLogger(NotificacaoValidator.class);
    
    @Override
    public boolean supports(Class<?> clazz) {
        return NotificacaoDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        NotificacaoDTO notificacao = (NotificacaoDTO) target;
        
        logger.debug("Validando notificação");
        
        // Validação do assunto
        if (notificacao.getAssunto() == null || notificacao.getAssunto().trim().isEmpty()) {
            errors.rejectValue("assunto", "notificacao.assunto.required", "Assunto é obrigatório");
        } else if (notificacao.getAssunto().length() > 100) {
            errors.rejectValue("assunto", "notificacao.assunto.tooLong", "Assunto deve ter no máximo 100 caracteres");
        }
        
        // Validação da descrição
        if (notificacao.getDescricao() == null || notificacao.getDescricao().trim().isEmpty()) {
            errors.rejectValue("descricao", "notificacao.descricao.required", "Descrição é obrigatória");
        } else if (notificacao.getDescricao().length() > 500) {
            errors.rejectValue("descricao", "notificacao.descricao.tooLong", "Descrição deve ter no máximo 500 caracteres");
        }
        
        logger.debug("Validação de notificação concluída. Erros: {}", errors.hasErrors());
    }
}
