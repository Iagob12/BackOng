package com.ong.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para usuários sociais completarem seu cadastro com senha
 */
public class CompletarCadastroDTO {
    
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    private String email;
    
    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 6, message = "Senha deve ter pelo menos 6 caracteres")
    private String senha;
    
    @NotBlank(message = "Confirmação de senha é obrigatória")
    private String confirmarSenha;
    
    public CompletarCadastroDTO() {}
    
    public CompletarCadastroDTO(String email, String senha, String confirmarSenha) {
        this.email = email;
        this.senha = senha;
        this.confirmarSenha = confirmarSenha;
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
    
    public String getConfirmarSenha() {
        return confirmarSenha;
    }
    
    public void setConfirmarSenha(String confirmarSenha) {
        this.confirmarSenha = confirmarSenha;
    }
    
    /**
     * Verifica se as senhas coincidem
     */
    public boolean senhasCoincidem() {
        return senha != null && senha.equals(confirmarSenha);
    }
    
    /**
     * Valida se o DTO está completo e válido
     */
    public boolean isValid() {
        return email != null && !email.trim().isEmpty() &&
               senha != null && !senha.trim().isEmpty() &&
               confirmarSenha != null && !confirmarSenha.trim().isEmpty() &&
               senhasCoincidem();
    }
}
