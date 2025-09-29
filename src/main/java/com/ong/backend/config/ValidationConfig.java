package com.ong.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.ong.backend.validators.CompletarCadastroValidator;
import com.ong.backend.validators.DoacaoValidator;
import com.ong.backend.validators.EventoValidator;
import com.ong.backend.validators.NotificacaoValidator;
import com.ong.backend.validators.ParticipacaoEventoValidator;
import com.ong.backend.validators.UsuarioValidator;
import com.ong.backend.validators.VincularContaValidator;

import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configuração global para validações e tratamento de erros
 */
@Configuration
@ControllerAdvice
public class ValidationConfig {

    private static final Logger logger = LoggerFactory.getLogger(ValidationConfig.class);

    @Autowired
    private UsuarioValidator usuarioValidator;
    
    @Autowired
    private DoacaoValidator doacaoValidator;
    
    @Autowired
    private CompletarCadastroValidator completarCadastroValidator;
    
    @Autowired
    private VincularContaValidator vincularContaValidator;
    
    @Autowired
    private ParticipacaoEventoValidator participacaoEventoValidator;
    
    @Autowired
    private EventoValidator eventoValidator;
    
    @Autowired
    private NotificacaoValidator notificacaoValidator;
    
    @Bean
    public LocalValidatorFactoryBean validator() {
        return new LocalValidatorFactoryBean();
    }
    
    /**
     * Handler para erros de validação de argumentos de método
     * @param ex Exceção de validação
     * @return Resposta com detalhes dos erros de validação
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String fieldName = error.getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("mensagem", "Erro de validação");
        response.put("erros", errors);
        
        logger.error("Erro de validação: {}", errors);
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handler global para erros de JSON mal formatado
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e) {
        
        logger.error("❌ Erro ao processar JSON: {}", e.getMessage());
        
        String errorMessage = "Formato de dados inválido";
        String suggestion = "Verifique se está enviando um JSON válido";
        
        // Detecta o tipo específico de erro
        if (e.getCause() instanceof MismatchedInputException) {
            MismatchedInputException mie = (MismatchedInputException) e.getCause();
            if (mie.getMessage().contains("String-argument constructor")) {
                errorMessage = "Dados inválidos: string recebida onde objeto JSON era esperado";
                suggestion = "Envie um objeto JSON completo, não apenas uma string";
            } else if (mie.getMessage().contains("Cannot construct instance")) {
                errorMessage = "Tipo de dados inválido";
                suggestion = "Verifique os tipos dos campos enviados";
            }
        } else if (e.getCause() instanceof InvalidFormatException) {
            errorMessage = "Formato de dados inválido";
            suggestion = "Verifique se os valores estão no formato correto";
        }
        
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", errorMessage);
        error.put("suggestion", suggestion);
        error.put("example", Map.of(
            "nome", "João Silva",
            "email", "joao@exemplo.com",
            "senha", "123456"
        ));
        
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Handler global para violações de validação
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> errors = new HashMap<>();

        ex.getConstraintViolations().forEach(violation -> {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            Object invalidValue = violation.getInvalidValue();
            
            // Sanitizar valores inválidos para evitar exposição de dados sensíveis
            if (field.contains("senha") || field.contains("password")) {
                invalidValue = "*****";
            }
            
            Map<String, Object> errorDetails = new HashMap<>();
            errorDetails.put("mensagem", message);
            errorDetails.put("valorInvalido", invalidValue);
            
            errors.put(field, errorDetails);
        });

        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("mensagem", "Erro de validação");
        response.put("erros", errors);

        logger.error("Erro de validação: {}", errors.keySet().stream().collect(Collectors.joining(", ")));

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handler global para erros de validação de argumentos
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException e) {
        
        logger.error("❌ Argumento ilegal: {}", e.getMessage());
        
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", "Dados inválidos");
        error.put("message", e.getMessage());
        
        return ResponseEntity.badRequest().body(error);
    }
}
