package com.ong.backend.dto;

import java.time.LocalDateTime;

import com.ong.backend.entities.StatusVoluntario;
import com.ong.backend.entities.Voluntario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VoluntarioDTO {

	private Long id;
	
	@NotNull(message = "ID do usuário é obrigatório")
	private Long idUsuario;
    
    @NotNull(message = "CPF é obrigatório")
    @Pattern(regexp = "^\\d{11}$", message = "CPF deve conter 11 dígitos")
    private String cpf;
    
    @NotBlank(message = "Telefone é obrigatório")
    @Pattern(regexp = "^\\d{10,11}$", message = "Telefone deve conter entre 10 e 11 dígitos")
    private String telefone;
    
    @NotBlank(message = "Data de nascimento é obrigatória")
    @Pattern(regexp = "^\\d{2}/\\d{2}/\\d{4}$", message = "Data de nascimento deve estar no formato dd/mm/aaaa")
    private String dataNascimento;
    
    @NotBlank(message = "Endereço é obrigatório")
    @Size(min = 5, max = 200, message = "Endereço deve ter entre 5 e 200 caracteres")
    private String endereco;
    
    private LocalDateTime dataVoluntario;
    
    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 10, max = 1000, message = "Descrição deve ter entre 10 e 1000 caracteres")
    private String descricao;
    
    private StatusVoluntario status;
	
	public VoluntarioDTO() {
	}

	public VoluntarioDTO(Long id, Long idUsuario, String cpf, String telefone, String dataNascimento, String endereco,
			LocalDateTime dataVoluntario, String descricao, StatusVoluntario status) {
		this.id = id;
		this.idUsuario = idUsuario;
		this.cpf = cpf;
		this.telefone = telefone;
		this.dataNascimento = dataNascimento;
		this.endereco = endereco;
		this.dataVoluntario = dataVoluntario;
		this.descricao = descricao;
		this.status = status;
	}

	public VoluntarioDTO(Voluntario entity) {
		this.id = entity.getId();
		this.cpf = entity.getCpf();
		this.idUsuario = entity.getIdUsuario().getId();
		this.telefone = entity.getTelefone();
		this.dataNascimento = entity.getDataNascimento();
		this.endereco = entity.getEndereco();
		this.dataVoluntario = entity.getDataVoluntario();
		this.descricao = entity.getDescricao();
		this.status = entity.getStatus();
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
	public String getCpf() {
		return cpf;
	}
	public void setCpf(String cpf) {
		this.cpf = cpf;
	}
	public String getTelefone() {
		return telefone;
	}
	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}
	public String getDataNascimento() {
		return dataNascimento;
	}
	public void setDataNascimento(String dataNascimento) {
		this.dataNascimento = dataNascimento;
	}
	public String getEndereco() {
		return endereco;
	}
	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}
	public LocalDateTime getDataVoluntario() {
		return dataVoluntario;
	}
	public void setDataVoluntario(LocalDateTime dataVoluntario) {
		this.dataVoluntario = dataVoluntario;
	}
	public String getDescricao() {
		return descricao;
	}
	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	public StatusVoluntario getStatus() {
		return status;
	}
	public void setStatus(StatusVoluntario status) {
		this.status = status;
	}
}
