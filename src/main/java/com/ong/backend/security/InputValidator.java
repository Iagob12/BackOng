package com.ong.backend.security;

import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * Classe utilitária para validação e sanitização de entradas de usuário
 * para prevenir ataques de injeção SQL, XSS e outros
 */
@Component
public class InputValidator {

    // Padrão para validar e-mails
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    // Padrão para validar nomes (letras, espaços e alguns caracteres especiais)
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[\\p{L}\\s.'\\-,]{2,100}$");
    
    // Padrão para validar senhas (mínimo 8 caracteres, pelo menos uma letra e um número)
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,}$");
    
    /**
     * Valida se o e-mail está em formato correto
     * @param email E-mail a ser validado
     * @return true se o e-mail é válido, false caso contrário
     */
    public boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Valida se o nome está em formato correto
     * @param name Nome a ser validado
     * @return true se o nome é válido, false caso contrário
     */
    public boolean isValidName(String name) {
        if (name == null) {
            return false;
        }
        return NAME_PATTERN.matcher(name).matches();
    }
    
    /**
     * Valida se a senha atende aos requisitos de segurança
     * @param password Senha a ser validada
     * @return true se a senha é válida, false caso contrário
     */
    public boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Sanitiza texto para prevenir ataques XSS
     * @param input Texto a ser sanitizado
     * @return Texto sanitizado
     */
    public String sanitizeHtml(String input) {
        if (input == null) {
            return null;
        }
        // Remove tags HTML e JavaScript
        String sanitized = input.replaceAll("<[^>]*>", "");
        sanitized = sanitized.replaceAll("<script\\b[^<]*(?:(?!</script>)<[^<]*)*</script>", "");
        sanitized = sanitized.replaceAll("javascript:", "");
        sanitized = sanitized.replaceAll("eval\\((.*)\\)", "");
        sanitized = sanitized.replaceAll("[\\\"\\\']\\\\.\\\\+[\\\"\\\']", "");
        return sanitized;
    }
    
    /**
     * Sanitiza entrada para prevenir ataques de injeção SQL
     * @param input Texto a ser sanitizado
     * @return Texto sanitizado
     */
    public String sanitizeSql(String input) {
        if (input == null) {
            return null;
        }
        // Remove caracteres que podem ser usados em injeção SQL
        String sanitized = input.replaceAll("[;\\-\\-]", "");
        sanitized = sanitized.replaceAll("(?i)\\bUNION\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bSELECT\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bFROM\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bWHERE\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bDROP\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bTRUNCATE\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bDELETE\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bINSERT\\b", "");
        sanitized = sanitized.replaceAll("(?i)\\bUPDATE\\b", "");
        return sanitized;
    }
}