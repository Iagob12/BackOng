package com.ong.backend.dto;

import java.util.Map;

/**
 * DTO para armazenar informações do usuário obtidas via OAuth2
 */
public class OAuth2UserInfo {
    private String id;
    private String name;
    private String email;
    private String imageUrl;
    private String provider;
    private Map<String, Object> attributes;
    private boolean needsPassword; // Indica se o usuário social precisa definir senha
    private boolean accountLinked; // Indica se a conta foi vinculada com uma existente

    public OAuth2UserInfo() {
        this.needsPassword = false; // Valor padrão
        this.accountLinked = false; // Valor padrão
    }

    public OAuth2UserInfo(String id, String name, String email, String imageUrl, String provider, Map<String, Object> attributes) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.imageUrl = imageUrl;
        this.provider = provider;
        this.attributes = attributes;
        this.needsPassword = false; // Valor padrão
        this.accountLinked = false; // Valor padrão
    }

    // Getters e Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }
    
    public boolean isNeedsPassword() {
        return needsPassword;
    }
    
    public void setNeedsPassword(boolean needsPassword) {
        this.needsPassword = needsPassword;
    }
    
    public boolean isAccountLinked() {
        return accountLinked;
    }
    
    public void setAccountLinked(boolean accountLinked) {
        this.accountLinked = accountLinked;
    }

    @Override
    public String toString() {
        return "OAuth2UserInfo{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", provider='" + provider + '\'' +
                ", needsPassword=" + needsPassword +
                ", accountLinked=" + accountLinked +
                '}';
    }
}
