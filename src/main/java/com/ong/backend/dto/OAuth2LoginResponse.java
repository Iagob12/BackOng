package com.ong.backend.dto;

/**
 * DTO para resposta de login OAuth2
 */
public class OAuth2LoginResponse {
    private String token;
    private String email;
    private String name;
    private String provider;
    private String message;
    private boolean success;

    public OAuth2LoginResponse() {}

    public OAuth2LoginResponse(String token, String email, String name, String provider, String message, boolean success) {
        this.token = token;
        this.email = email;
        this.name = name;
        this.provider = provider;
        this.message = message;
        this.success = success;
    }

    // Construtor para sucesso
    public static OAuth2LoginResponse success(String token, String email, String name, String provider) {
        return new OAuth2LoginResponse(token, email, name, provider, "Login realizado com sucesso!", true);
    }

    // Construtor para erro
    public static OAuth2LoginResponse error(String message) {
        return new OAuth2LoginResponse(null, null, null, null, message, false);
    }

    // Getters e Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
