package com.ong.backend.dto;

import java.time.LocalDateTime;

import com.ong.backend.entities.Blog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BlogDTO {
	private Long id;
	
	@NotNull(message = "ID do usuário é obrigatório")
	private Long idUsuario;
	
	@NotBlank(message = "Título é obrigatório")
	@Size(min = 3, max = 100, message = "Título deve ter entre 3 e 100 caracteres")
	private String titulo;
	
	@NotBlank(message = "Descrição é obrigatória")
	@Size(min = 10, max = 2000, message = "Descrição deve ter entre 10 e 2000 caracteres")
	private String descricao;
	
	private String imgUrl;
	
	// Campo adicionado para compatibilidade com requisições do frontend
	private String urlNoticia;
	
	@NotBlank(message = "Bairro é obrigatório")
	@Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres")
	private String bairro;
	
	private boolean anonima;
	private LocalDateTime dataPostagem;
	
	public BlogDTO() {
	}
	
	public BlogDTO(Long id, Long idUsuario, String titulo, String descricao, String imgUrl, String urlNoticia, String bairro, boolean anonima, LocalDateTime dataPostagem) {
		this.id = id;
		this.idUsuario = idUsuario;
		this.titulo = titulo;
		this.descricao = descricao;
		this.imgUrl = imgUrl;
		this.urlNoticia = urlNoticia;
		this.bairro = bairro;
		this.anonima = anonima;
		this.dataPostagem = dataPostagem;
	}

	public BlogDTO(Blog entity) {
		this.id = entity.getId();
		this.idUsuario = entity.getIdUsuario().getId();
		this.titulo = entity.getTitulo();
		this.descricao = entity.getDescricao();
		this.imgUrl = entity.getImgUrl();
		// urlNoticia é um campo apenas para compatibilidade com o frontend
		this.urlNoticia = null;
		this.bairro = entity.getBairro();
		this.anonima = entity.isAnonima();
		this.dataPostagem = entity.getDataPostagem();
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

	public boolean isAnonima() {
		return anonima;
	}

	public void setAnonima(boolean anonima) {
		this.anonima = anonima;
	}

	public LocalDateTime getDataPostagem() {
		return dataPostagem;
	}

	public void setDataPostagem(LocalDateTime dataPostagem) {
		this.dataPostagem = dataPostagem;
	}
	
	public String getUrlNoticia() {
		return urlNoticia;
	}
	
	public void setUrlNoticia(String urlNoticia) {
		this.urlNoticia = urlNoticia;
	}
	
}
