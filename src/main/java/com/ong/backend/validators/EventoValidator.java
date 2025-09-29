package com.ong.backend.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.ong.backend.dto.EventoDTO;

/**
 * Validador personalizado para eventos
 */
@Component
public class EventoValidator implements Validator {

    private static final Logger logger = LoggerFactory.getLogger(EventoValidator.class);
    
    @Override
    public boolean supports(Class<?> clazz) {
        return EventoDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        EventoDTO evento = (EventoDTO) target;
        
        logger.debug("Validando evento: {}", evento.getNome());
        
        // Validação do nome
        if (evento.getNome() == null || evento.getNome().trim().isEmpty()) {
            errors.rejectValue("nome", "evento.nome.required", "Nome é obrigatório");
        } else if (evento.getNome().length() < 3) {
            errors.rejectValue("nome", "evento.nome.tooShort", "Nome deve ter pelo menos 3 caracteres");
        } else if (evento.getNome().length() > 100) {
            errors.rejectValue("nome", "evento.nome.tooLong", "Nome deve ter no máximo 100 caracteres");
        }
        
        // Validação da descrição
        if (evento.getDescricao() == null || evento.getDescricao().trim().isEmpty()) {
            errors.rejectValue("descricao", "evento.descricao.required", "Descrição é obrigatória");
        } else if (evento.getDescricao().length() > 1000) {
            errors.rejectValue("descricao", "evento.descricao.tooLong", "Descrição deve ter no máximo 1000 caracteres");
        }
        
        // Validação da data
        if (evento.getData() == null) {
            errors.rejectValue("data", "evento.data.required", "Data é obrigatória");
        }
        
        // Validação do local
        if (evento.getLocal() == null || evento.getLocal().trim().isEmpty()) {
            errors.rejectValue("local", "evento.local.required", "Local é obrigatório");
        } else if (evento.getLocal().length() > 200) {
            errors.rejectValue("local", "evento.local.tooLong", "Local deve ter no máximo 200 caracteres");
        }
        
        logger.debug("Validação de evento concluída. Erros: {}", errors.hasErrors());
    }
}
