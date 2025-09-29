package com.ong.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Configuração específica para resolver problemas de serialização circular
 * Esta configuração tem prioridade sobre a JacksonConfig
 */
@Configuration
public class ObjectMapperConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapperWithCircularReferencePrevention() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Registra módulo para lidar com datas Java 8
        mapper.registerModule(new JavaTimeModule());
        
        // Configura para não falhar em referências circulares
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        
        // Desabilita a serialização de referências circulares
        mapper.disable(SerializationFeature.FAIL_ON_SELF_REFERENCES);
        
        // Configura para usar timestamps em vez de arrays para datas
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, true);
        
        return mapper;
    }
}