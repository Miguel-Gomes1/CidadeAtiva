package br.com.cidadeativa.model;

import java.util.UUID; //gera um identificador aleatório
import java.time.LocalDateTime;

public class Denuncia {

    private Long id;
    private String protocolo;
    private String titulo;
    private String descricao;
    private LocalDateTime dataRegistro;
    private Prioridade prioridade;
    private StatusDenuncia status;

    public Denuncia() {
    }

    public Denuncia(String titulo, String descricao, Prioridade prioridade) {
        this.titulo = titulo; //Guarda o título recebido no objeto.
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.dataRegistro = LocalDateTime.now();//Registra a data e hora atuais.
        this.status = StatusDenuncia.RECEBIDA;

        this.protocolo = "PR-" +
                UUID.randomUUID()
                        .toString()//Converte o identificador em texto.
                        .substring(0, 8) //Seleciona os primeiros oito caracteres.
                        .toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProtocolo() {
        return protocolo;
    }

    public void setProtocolo(String protocolo) {
        this.protocolo = protocolo;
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

    public LocalDateTime getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDateTime dataRegistro) {
        this.dataRegistro = dataRegistro;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }

    public StatusDenuncia getStatus() {
        return status;
    }

    public void setStatus(StatusDenuncia status) {
        this.status = status;
    }
}


