package com.ong.backend.dto;

import com.ong.backend.entities.StatusRole;
import com.ong.backend.entities.Usuario;
import com.ong.backend.enums.TipoCadastro;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UsuarioDTO {
	private Long id;
	
	@Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
	@Pattern(regexp = "^[\\p{L}\\s.'\\-]+$", message = "Nome deve conter apenas letras, espaços e caracteres especiais limitados")
	private String nome;
	
	@NotBlank(message = "Email é obrigatório")
	@Email(message = "Email deve ser válido")
	@Size(max = 100, message = "Email deve ter no máximo 100 caracteres")
	private String email;
	
	@Size(min = 6, max = 100, message = "Senha deve ter entre 6 e 100 caracteres")
	private String senha;
	
	private StatusRole role;
	private TipoCadastro tipoCadastro;
	
	public UsuarioDTO() {
		this.tipoCadastro = TipoCadastro.NORMAL; // Valor padrão
	}

	public UsuarioDTO(Long id, String nome, String email, String senha, StatusRole role) {
		this.id = id;
		this.nome = nome;
		this.email = email;
		this.senha = senha;
		this.role = role;
		this.tipoCadastro = TipoCadastro.NORMAL;
	}
	
	public UsuarioDTO(Long id, String nome, String email, String senha, StatusRole role, TipoCadastro tipoCadastro) {
		this.id = id;
		this.nome = nome;
		this.email = email;
		this.senha = senha;
		this.role = role;
		this.tipoCadastro = tipoCadastro;
	}
	
	public UsuarioDTO(Usuario entity) {
		this.id = entity.getId();
		this.nome = entity.getNome();
		this.email = entity.getEmail();
		this.senha = entity.getSenha();
		this.role = entity.getRole();
		this.tipoCadastro = entity.getTipoCadastro();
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
	public String getSenha() {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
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
	
	/**
	 * Verifica se é um usuário social
	 */
	public boolean isSocialUser() {
		return tipoCadastro != null && tipoCadastro.isSocial();
	}
	
	/**
	 * Verifica se é um usuário normal
	 */
	public boolean isNormalUser() {
		return tipoCadastro != null && tipoCadastro.isNormal();
	}
}
