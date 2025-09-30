package com.ong.backend.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.ong.backend.enums.TipoCadastro;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_usuarios")
public class Usuario implements UserDetails{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String nome;
	@Column(unique= true)
	private String email;
	private String senha;
	@Enumerated(EnumType.STRING)
    private StatusRole role;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "tipo_cadastro")
	private TipoCadastro tipoCadastro;
	
	@Column(name = "ativo", nullable = false)
	private boolean ativo = true;
	
	@Column(name = "require_password_change")
	private boolean requirePasswordChange = false;
	
	@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-doacoes")
	private List<Doacao> doacoes;
	
	@OneToMany(mappedBy = "idUsuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-blogs")
	private List<Blog> blogs;
	
	@OneToMany(mappedBy = "idUsuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-comentarios")
	private List<Comentario> comentarios;
	
	@OneToMany(mappedBy = "idUsuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-inscricoes")
	private List<Inscricao> inscricoes;
	
	@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-participacoes")
    private List<ParticipacaoEvento> participacoes = new ArrayList<>();
	
	@OneToOne(mappedBy = "idUsuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-voluntario")
	private Voluntario voluntario;
	
	@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-notificacoes")
	private List<NotificacaoUsuario> notificacoes = new ArrayList<>();
	
	@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference(value = "usuario-pagamentos")
	private List<Pagamento> pagamentos = new ArrayList<>();

	
	public Usuario() {
		this.tipoCadastro = TipoCadastro.NORMAL; // Valor padrão
	}

	public Usuario(Long id, String nome, String email, String senha, StatusRole role) {
		this.id = id;
		this.nome = nome;
		this.email = email;
		this.senha = senha;
		this.role = role;
		this.tipoCadastro = TipoCadastro.NORMAL;
	}

	public Usuario(String nome, String email, String senha, StatusRole role) {
		this.nome = nome;
		this.email = email;
		this.senha = senha;
		this.role = role;
		this.tipoCadastro = TipoCadastro.NORMAL;
	}
	
	/**
	 * Construtor para usuários OAuth2
	 */
	public Usuario(String nome, String email, String senha, StatusRole role, TipoCadastro tipoCadastro) {
		this.nome = nome;
		this.email = email;
		this.senha = senha;
		this.role = role;
		this.tipoCadastro = tipoCadastro;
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
	 * Verifica se o usuário tem senha definida
	 */
	public boolean hasPassword() {
		return senha != null && !senha.trim().isEmpty();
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
	
	/**
	 * Verifica se o usuário está ativo
	 */
	public boolean isAtivo() {
		return ativo;
	}
	
	/**
	 * Define se o usuário está ativo
	 */
	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
	
	/**
	 * Verifica se o usuário precisa trocar a senha
	 */
	public boolean isRequirePasswordChange() {
		return requirePasswordChange;
	}
	
	/**
	 * Define se o usuário precisa trocar a senha
	 */
	public void setRequirePasswordChange(boolean requirePasswordChange) {
		this.requirePasswordChange = requirePasswordChange;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
	}

	@Override
	public String getPassword() {
		return senha;
	}

	@Override
	public String getUsername() {
		return email;
	}
	
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}
	
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}
	
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
	
	@Override
	public boolean isEnabled() {
		return true;
	}
}
