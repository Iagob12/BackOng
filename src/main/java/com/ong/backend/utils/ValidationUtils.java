package com.ong.backend.utils;

import org.springframework.validation.Errors;

/**
 * Classe utilitária para validações comuns entre os validadores
 */
public class ValidationUtils {
    
    /**
     * Valida um campo de texto obrigatório
     * @param value Valor do campo
     * @param fieldName Nome do campo
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateRequiredField(String value, String fieldName, Errors errors, 
                                              String errorCode, String errorMessage) {
        if (value == null || value.trim().isEmpty()) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
    
    /**
     * Valida o tamanho máximo de um campo de texto
     * @param value Valor do campo
     * @param maxLength Tamanho máximo permitido
     * @param fieldName Nome do campo
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateMaxLength(String value, int maxLength, String fieldName, 
                                          Errors errors, String errorCode, String errorMessage) {
        if (value != null && value.length() > maxLength) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
    
    /**
     * Valida o tamanho mínimo de um campo de texto
     * @param value Valor do campo
     * @param minLength Tamanho mínimo permitido
     * @param fieldName Nome do campo
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateMinLength(String value, int minLength, String fieldName, 
                                          Errors errors, String errorCode, String errorMessage) {
        if (value != null && value.length() < minLength) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
    
    /**
     * Valida um campo numérico obrigatório
     * @param value Valor do campo
     * @param fieldName Nome do campo
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateRequiredNumber(Number value, String fieldName, Errors errors, 
                                               String errorCode, String errorMessage) {
        if (value == null) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
    
    /**
     * Valida um valor mínimo para um campo numérico
     * @param value Valor do campo
     * @param minValue Valor mínimo permitido
     * @param fieldName Nome do campo
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateMinValue(Number value, Number minValue, String fieldName, 
                                         Errors errors, String errorCode, String errorMessage) {
        if (value != null && value.doubleValue() < minValue.doubleValue()) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
    
    /**
     * Valida um valor máximo para um campo numérico
     * @param value Valor do campo
     * @param maxValue Valor máximo permitido
     * @param fieldName Nome do campo
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateMaxValue(Number value, Number maxValue, String fieldName, 
                                         Errors errors, String errorCode, String errorMessage) {
        if (value != null && value.doubleValue() > maxValue.doubleValue()) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
    
    /**
     * Valida se dois campos são iguais
     * @param value1 Valor do primeiro campo
     * @param value2 Valor do segundo campo
     * @param fieldName Nome do campo a ser marcado com erro
     * @param errors Objeto de erros
     * @param errorCode Código do erro
     * @param errorMessage Mensagem de erro
     * @return true se válido, false caso contrário
     */
    public static boolean validateFieldsMatch(Object value1, Object value2, String fieldName, 
                                            Errors errors, String errorCode, String errorMessage) {
        if (value1 == null && value2 == null) {
            return true;
        }
        if (value1 == null || value2 == null || !value1.equals(value2)) {
            errors.rejectValue(fieldName, errorCode, errorMessage);
            return false;
        }
        return true;
    }
}