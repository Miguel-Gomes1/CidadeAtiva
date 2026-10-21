
package br.com.cidadeativa.dto;

import br.com.cidadeativa.model.Prioridade;

public class DenunciaRequest {

    private String titulo;
    private String descricao;
    private Prioridade prioridade;

    public DenunciaRequest() {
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

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }
}
