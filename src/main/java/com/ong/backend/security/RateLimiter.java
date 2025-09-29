package com.ong.backend.security;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

/**
 * Implementação de um limitador de taxa para prevenir ataques de força bruta
 * e abuso de recursos da API
 */
@Component
public class RateLimiter {

    // Armazena o número de requisições por IP
    private final Map<String, RequestCount> requestCounts = new ConcurrentHashMap<>();
    
    // Limite de requisições por minuto
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    
    // Limite de requisições por hora para endpoints sensíveis
    private static final int MAX_SENSITIVE_REQUESTS_PER_HOUR = 10;
    
    /**
     * Verifica se um IP excedeu o limite de requisições por minuto
     * @param ipAddress Endereço IP do cliente
     * @return true se o limite foi excedido, false caso contrário
     */
    public boolean isRateLimited(String ipAddress) {
        long currentTime = System.currentTimeMillis();
        RequestCount count = requestCounts.computeIfAbsent(ipAddress, k -> new RequestCount());
        
        // Limpa contadores antigos
        if (currentTime - count.getLastResetTime() > TimeUnit.MINUTES.toMillis(1)) {
            count.resetCount();
            count.setLastResetTime(currentTime);
        }
        
        // Incrementa contador e verifica limite
        count.incrementCount();
        return count.getCount() > MAX_REQUESTS_PER_MINUTE;
    }
    
    /**
     * Verifica se um IP excedeu o limite de requisições para endpoints sensíveis
     * @param ipAddress Endereço IP do cliente
     * @return true se o limite foi excedido, false caso contrário
     */
    public boolean isSensitiveEndpointRateLimited(String ipAddress) {
        long currentTime = System.currentTimeMillis();
        RequestCount count = requestCounts.computeIfAbsent(ipAddress + "-sensitive", k -> new RequestCount());
        
        // Limpa contadores antigos
        if (currentTime - count.getLastResetTime() > TimeUnit.HOURS.toMillis(1)) {
            count.resetCount();
            count.setLastResetTime(currentTime);
        }
        
        // Incrementa contador e verifica limite
        count.incrementCount();
        return count.getCount() > MAX_SENSITIVE_REQUESTS_PER_HOUR;
    }
    
    /**
     * Classe interna para armazenar contadores de requisições
     */
    private static class RequestCount {
        private int count;
        private long lastResetTime;
        
        public RequestCount() {
            this.count = 0;
            this.lastResetTime = System.currentTimeMillis();
        }
        
        public void incrementCount() {
            count++;
        }
        
        public void resetCount() {
            count = 0;
        }
        
        public int getCount() {
            return count;
        }
        
        public long getLastResetTime() {
            return lastResetTime;
        }
        
        public void setLastResetTime(long lastResetTime) {
            this.lastResetTime = lastResetTime;
        }
    }
}