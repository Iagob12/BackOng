package com.ong.backend.dto;

import com.ong.backend.entities.StatusRole;
import com.ong.backend.entities.TipoCadastro;
import com.ong.backend.entities.Usuario;

/**
 * DTO para retornar dados do usuário sem referências circulares
 */
public class UsuarioResponseDTO {
    
    private Long id;
    private String nome;
    private String email;
    private StatusRole role;
    private TipoCadastro tipoCadastro;
    
    public UsuarioResponseDTO() {
    }
    
    public UsuarioResponseDTO(Usuario usuario) {
        this.id = usuario.getId();
        this.nome = usuario.getNome();
        this.email = usuario.getEmail();
        this.role = usuario.getRole();
        this.tipoCadastro = usuario.getTipoCadastro();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public StatusRole getRole() {
        return role;
    }

    public void setRole(StatusRole role) {
        this.role = role;
    }

    public TipoCadastro getTipoCadastro() {
        return tipoCadastro;
    }

    public void setTipoCadastro(TipoCadastro tipoCadastro) {
        this.tipoCadastro = tipoCadastro;
    }
}