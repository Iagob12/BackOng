package com.ong.backend.enums;

/**
 * Enum para diferenciar os tipos de cadastro de usuários
 */
public enum TipoCadastro {
    
    /**
     * Usuário cadastrado tradicionalmente (email + senha)
     */
    NORMAL("NORMAL"),
    
    /**
     * Usuário cadastrado via Google OAuth2
     */
    SOCIAL_GOOGLE("SOCIAL_GOOGLE"),
    
    /**
     * Usuário cadastrado via Facebook OAuth2
     */
    SOCIAL_FACEBOOK("SOCIAL_FACEBOOK");
    
    private final String valor;
    
    TipoCadastro(String valor) {
        this.valor = valor;
    }
    
    public String getValor() {
        return valor;
    }
    
    /**
     * Converte string para enum
     */
    public static TipoCadastro fromString(String valor) {
        for (TipoCadastro tipo : TipoCadastro.values()) {
            if (tipo.valor.equalsIgnoreCase(valor)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de cadastro inválido: " + valor);
    }
    
    /**
     * Verifica se é um cadastro social
     */
    public boolean isSocial() {
        return this == SOCIAL_GOOGLE || this == SOCIAL_FACEBOOK;
    }
    
    /**
     * Verifica se é um cadastro normal
     */
    public boolean isNormal() {
        return this == NORMAL;
    }
    
    @Override
    public String toString() {
        return valor;
    }
}
