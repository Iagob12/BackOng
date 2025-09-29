package com.ong.backend.dto;

import java.time.LocalDateTime;

import com.ong.backend.entities.Doacao;
import com.ong.backend.entities.TipoDoacao;

/**
 * DTO para retornar dados da doação sem referências circulares
 */
public class DoacaoResponseDTO {
    
    private Long id;
    private Long idUsuario;
    private String nomeUsuario;
    private TipoDoacao tipoDoacao;
    private Double valor;
    private LocalDateTime dataDoacao;
    
    public DoacaoResponseDTO() {
    }
    
    public DoacaoResponseDTO(Doacao doacao) {
        this.id = doacao.getId();
        this.tipoDoacao = doacao.getTipoDoacao();
        this.valor = doacao.getValor();
        this.dataDoacao = doacao.getDataDoacao();
        
        // Evita NullPointerException se o usuário for nulo
        if (doacao.getUsuario() != null) {
            this.idUsuario = doacao.getUsuario().getId();
            this.nomeUsuario = doacao.getUsuario().getNome();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public TipoDoacao getTipoDoacao() {
        return tipoDoacao;
    }

    public void setTipoDoacao(TipoDoacao tipoDoacao) {
        this.tipoDoacao = tipoDoacao;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public LocalDateTime getDataDoacao() {
        return dataDoacao;
    }

    public void setDataDoacao(LocalDateTime dataDoacao) {
        this.dataDoacao = dataDoacao;
    }
}