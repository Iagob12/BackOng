package com.ong.backend.enums;

/**
 * Enum para identificar os provedores de autenticação social
 */
public enum SocialProvider {
    GOOGLE("google"),
    FACEBOOK("facebook");

    private final String providerType;

    SocialProvider(String providerType) {
        this.providerType = providerType;
    }

    public String getProviderType() {
        return providerType;
    }

    public static SocialProvider fromString(String text) {
        for (SocialProvider provider : SocialProvider.values()) {
            if (provider.providerType.equalsIgnoreCase(text)) {
                return provider;
            }
        }
        throw new IllegalArgumentException("Provedor social não reconhecido: " + text);
    }
}
