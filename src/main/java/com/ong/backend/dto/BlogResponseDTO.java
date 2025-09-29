package com.ong.backend.dto;

import java.time.LocalDateTime;
import com.ong.backend.entities.Blog;
import com.ong.backend.entities.StatusBlog;

/**
 * DTO para retornar dados do blog sem referências circulares
 */
public class BlogResponseDTO {
    
    private Long id;
    private String titulo;
    private String descricao;
    private String imgUrl;
    private String urlNoticia; // Campo adicionado para compatibilidade com o frontend
    private String bairro;
    private Boolean anonima;
    private LocalDateTime dataPostagem;
    private StatusBlog status;
    private Long idUsuario;
    private String nomeUsuario;
    
    public BlogResponseDTO() {
    }
    
    public BlogResponseDTO(Blog blog) {
        this.id = blog.getId();
        this.titulo = blog.getTitulo();
        this.descricao = blog.getDescricao();
        this.imgUrl = blog.getImgUrl();
        this.urlNoticia = null; // Campo apenas para compatibilidade com o frontend
        this.bairro = blog.getBairro();
        this.anonima = blog.getAnonima();
        this.dataPostagem = blog.getDataPostagem();
        this.status = blog.getStatus();
        
        // Evita NullPointerException se o usuário for nulo
        if (blog.getIdUsuario() != null) {
            this.idUsuario = blog.getIdUsuario().getId();
            this.nomeUsuario = blog.getIdUsuario().getNome();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public Boolean getAnonima() {
        return anonima;
    }

    public void setAnonima(Boolean anonima) {
        this.anonima = anonima;
    }

    public LocalDateTime getDataPostagem() {
        return dataPostagem;
    }

    public void setDataPostagem(LocalDateTime dataPostagem) {
        this.dataPostagem = dataPostagem;
    }

    public StatusBlog getStatus() {
        return status;
    }

    public void setStatus(StatusBlog status) {
        this.status = status;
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
    
    public String getUrlNoticia() {
        return urlNoticia;
    }

    public void setUrlNoticia(String urlNoticia) {
        this.urlNoticia = urlNoticia;
    }
}