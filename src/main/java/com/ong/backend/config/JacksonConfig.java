package com.ong.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return Jackson2ObjectMapperBuilder.json()
                .featuresToDisable(
                        // Desabilita falhas em propriedades desconhecidas
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        // Desabilita falhas em referências vazias
                        SerializationFeature.FAIL_ON_EMPTY_BEANS,
                        // Desabilita falhas em referências circulares
                        SerializationFeature.FAIL_ON_SELF_REFERENCES)
                .featuresToEnable(
                        // Formata datas como timestamps
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .modules(new JavaTimeModule())
                .visibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
                .build();
    }
}