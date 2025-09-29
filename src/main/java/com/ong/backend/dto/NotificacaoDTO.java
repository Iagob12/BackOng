package com.ong.backend.dto;

import com.ong.backend.entities.Notificacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NotificacaoDTO {
	private Long id;
	
	@NotBlank(message = "Assunto é obrigatório")
	@Size(min = 3, max = 100, message = "Assunto deve ter entre 3 e 100 caracteres")
	private String assunto;
	
	@NotBlank(message = "Descrição é obrigatória")
	@Size(min = 10, max = 1000, message = "Descrição deve ter entre 10 e 1000 caracteres")
	private String descricao;
	
	private String imgUrl;
	
	public NotificacaoDTO() {
	}

	public NotificacaoDTO(Long id, String assunto, String descricao, String imgUrl) {
		this.id = id;
		this.assunto = assunto;
		this.descricao = descricao;
		this.imgUrl = imgUrl;
	}

	public NotificacaoDTO(Notificacao entity) {
		this.id = entity.getId();
		this.assunto = entity.getAssunto();
		this.descricao = entity.getDescricao();
		this.imgUrl = entity.getImgUrl();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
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
}
