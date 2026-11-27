package br.com.cidadeativa.dto;

public class CadastroResponse {

    private final Long id;
    private final String nome;
    private final String email;
    private final String cpf;
    private final String telefone;

    public CadastroResponse(Long id, String nome, String email, String cpf, String telefone) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.telefone = telefone;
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

    public String getCpf() {
        return cpf;
    }
    public String getTelefone() {
        return telefone;
    }
}
