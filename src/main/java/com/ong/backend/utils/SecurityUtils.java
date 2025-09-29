package com.ong.backend.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Classe utilitária para funções de segurança e validação
 */
public class SecurityUtils {

    private static final Logger logger = LoggerFactory.getLogger(SecurityUtils.class);
    
    /**
     * Verifica se a senha atende aos requisitos de segurança
     * @param senha A senha a ser verificada
     * @return true se a senha for forte, false caso contrário
     */
    public static boolean isStrongPassword(String senha) {
        if (senha == null) {
            return false;
        }
        
        // Verifica se a senha tem pelo menos uma letra maiúscula
        boolean hasUppercase = !senha.equals(senha.toLowerCase());
        
        // Verifica se a senha tem pelo menos uma letra minúscula
        boolean hasLowercase = !senha.equals(senha.toUpperCase());
        
        // Verifica se a senha tem pelo menos um número
        boolean hasDigit = senha.matches(".*\\d.*");
        
        // Verifica se a senha tem pelo menos um caractere especial
        boolean hasSpecialChar = senha.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
        
        return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
    }
    
    /**
     * Sanitiza a entrada do usuário para prevenir ataques XSS
     * @param input A entrada a ser sanitizada
     * @return A entrada sanitizada
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        
        // Remove tags HTML e scripts
        String sanitized = input.replaceAll("<[^>]*>", "");
        
        // Escapa caracteres especiais
        sanitized = sanitized
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("/", "&#x2F;");
            
        return sanitized;
    }
    
    /**
     * Valida um endereço de email
     * @param email O email a ser validado
     * @return true se o email for válido, false caso contrário
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        // Padrão básico de validação de email
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
    
    /**
     * Valida um nome de usuário
     * @param nome O nome a ser validado
     * @return true se o nome for válido, false caso contrário
     */
    public static boolean isValidName(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }
        
        // Nome deve ter pelo menos 3 caracteres e no máximo 100
        if (nome.length() < 3 || nome.length() > 100) {
            return false;
        }
        
        // Nome deve conter apenas letras, espaços e alguns caracteres especiais
        return nome.matches("^[\\p{L}\\s.'\\-]+$");
    }
}
