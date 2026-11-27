
package br.com.cidadeativa.dto;

import br.com.cidadeativa.model.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DenunciaRequest {

    @NotBlank(message = "O título é obrigatório.")
    @Size(min = 5, max = 150,
          message = "O título deve ter entre 5 e 150 caracteres.")
    private String titulo;

    @NotBlank(message = "A descrição é obrigatória.")
    @Size(min = 10, max = 2000,
          message = "A descrição deve ter entre 10 e 2000 caracteres.")
    private String descricao;

    @NotNull(message = "A prioridade é obrigatória.")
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
