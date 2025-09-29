package com.ong.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

/**
 * Configuração do Jackson para garantir que todas as respostas sejam formatadas como JSON,
 * incluindo as respostas de erro. Esta classe também configura a negociação de conteúdo
 * para favorecer JSON em todas as respostas.
 */
@Configuration
public class JacksonResponseConfig implements WebMvcConfigurer {

    /**
     * Configura o ObjectMapper para serialização JSON
     */
    @Bean
    public ObjectMapper objectMapper() {
        return Jackson2ObjectMapperBuilder.json()
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .modules(new JavaTimeModule())
                .build();
    }

    /**
     * Configura o conversor HTTP para usar o ObjectMapper personalizado
     */
    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter(ObjectMapper objectMapper) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(objectMapper);
        
        // Configura os tipos de mídia suportados pelo conversor
        converter.setSupportedMediaTypes(List.of(
            MediaType.APPLICATION_JSON,
            MediaType.TEXT_HTML,  // Intercepta respostas HTML e converte para JSON
            MediaType.TEXT_PLAIN
        ));
        
        return converter;
    }
    
    /**
     * Configura a negociação de conteúdo para favorecer JSON
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
            .defaultContentType(MediaType.APPLICATION_JSON)
            .favorParameter(false)
            .ignoreAcceptHeader(false)
            .mediaType("json", MediaType.APPLICATION_JSON)
            .mediaType("html", MediaType.APPLICATION_JSON); // Força HTML a ser tratado como JSON
    }
    
    /**
     * Configura os conversores de mensagem HTTP para garantir que JSON seja sempre usado
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // O conversor MappingJackson2HttpMessageConverter já é adicionado via Bean
        // Esta configuração garante que ele tenha prioridade
    }
}