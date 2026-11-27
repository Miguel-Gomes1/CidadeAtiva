package br.com.cidadeativa.model;
import org.springframework.security.crypto.password.PasswordEncoder;

public class Usuario {

    private String nome;
    private Long id;
    private final String email;
    private final String cpf;
    private String senhaHash;
    private String telefone;

    public Usuario(String nome, String email, String cpf, String senhaHash, String telefone) {
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.senhaHash = senhaHash;
        this.telefone = telefone;
    }
    public String getNome() {
        return nome;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean senhaCorresponde(String senha, PasswordEncoder passwordEncoder) {
        return passwordEncoder.matches(senha, this.senhaHash);
    }

    public void atualizarSenhaHash(String novoHash) {
        this.senhaHash = novoHash;
    }
}
