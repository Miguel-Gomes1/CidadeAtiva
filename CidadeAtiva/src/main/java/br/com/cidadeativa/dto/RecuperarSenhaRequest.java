package br.com.cidadeativa.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RecuperarSenhaRequest {

@NotBlank
@Email
@Size (max = 254)
private String email;

@NotBlank
@Pattern (regexp = "\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "O CPF deve ter 11 dígitos ou estar no formato XXX.XXX.XXX-XX.")
private String cpf;

@NotBlank
@Size (min = 8, message = "A nova senha deve ter pelo menos 8 caracteres.")
private String novaSenha;

public String getEmail() {
    return email;
}

public void setEmail(String email) {
    this.email = email == null ? null : email.trim();
}

public String getCpf() {
    return cpf;
}
public void setCpf(String cpf) {
    this.cpf = cpf == null ? null : cpf.trim();
}

public String getNovaSenha() {
    return novaSenha;
}

public void setNovaSenha(String novaSenha) {
    this.novaSenha = novaSenha;
}
}
