package br.com.cidadeativa.dto;

public class LoginResponse {

    private final Long id;
    private final String nome;
    private final String email;

    public LoginResponse(Long id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }
}
