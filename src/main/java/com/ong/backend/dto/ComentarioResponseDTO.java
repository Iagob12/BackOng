package com.ong.backend.dto;

import java.time.LocalDateTime;

import com.ong.backend.entities.Comentario;

/**
 * DTO para retornar dados do comentário sem referências circulares
 */
public class ComentarioResponseDTO {
    
    private Long id;
    private String comentario;
    private Long idUsuario;
    private String nomeUsuario;
    private Long idBlog;
    private LocalDateTime dataComentario;
    
    public ComentarioResponseDTO() {
    }
    
    public ComentarioResponseDTO(Comentario comentario) {
        this.id = comentario.getId();
        this.comentario = comentario.getComentario();
        this.dataComentario = comentario.getDataComentario();
        
        // Evita NullPointerException se o usuário for nulo
        if (comentario.getIdUsuario() != null) {
            this.idUsuario = comentario.getIdUsuario().getId();
            this.nomeUsuario = comentario.getIdUsuario().getNome();
        }
        
        // Evita NullPointerException se o blog for nulo
        if (comentario.getIdBlog() != null) {
            this.idBlog = comentario.getIdBlog().getId();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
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

    public Long getIdBlog() {
        return idBlog;
    }

    public void setIdBlog(Long idBlog) {
        this.idBlog = idBlog;
    }

    public LocalDateTime getDataComentario() {
        return dataComentario;
    }

    public void setDataComentario(LocalDateTime dataComentario) {
        this.dataComentario = dataComentario;
    }
}