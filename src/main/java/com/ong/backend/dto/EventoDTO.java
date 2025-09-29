package com.ong.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.ong.backend.entities.Evento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class EventoDTO {
	
	private Long id;
	
	@NotBlank(message = "Nome do evento é obrigatório")
	@Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
	private String nome;
	
	@NotBlank(message = "Descrição do evento é obrigatória")
	@Size(min = 10, max = 2000, message = "Descrição deve ter entre 10 e 2000 caracteres")
	private String descricao;
	
	private String imgUrl;
	
	@NotNull(message = "Data do evento é obrigatória")
	private LocalDateTime data;
	
	@NotBlank(message = "Local do evento é obrigatório")
	@Size(max = 200, message = "Local deve ter no máximo 200 caracteres")
	private String local;
	
	public EventoDTO() {
	}
	
	public EventoDTO(Long id, String nome, String descricao, String imgUrl, LocalDateTime data, String local) {
		this.id = id;
		this.nome = nome;
		this.descricao = descricao;
		this.imgUrl = imgUrl;
		this.data = data;
		this.local = local;
	}

	public EventoDTO(Evento entity) {
		this.id = entity.getId();
		this.nome = entity.getNome();
		this.descricao = entity.getDescricao();
		this.imgUrl = entity.getImgUrl();
		this.data = entity.getData();
		this.local = entity.getLocal();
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

	public LocalDateTime getData() {
		return data;
	}

	public void setData(LocalDateTime data) {
		this.data = data;
	}

	public String getLocal() {
		return local;
	}

	public void setLocal(String local) {
		this.local = local;
	}

}
