
package br.com.cidadeativa.model;

import java.time.LocalDateTime;

public class HistoricoStatus {

    private Long denunciaId;
    private StatusDenuncia statusAnterior;
    private StatusDenuncia statusNovo;
    private LocalDateTime dataAlteracao;

    // Construtor: cria um registro do histórico.
    public HistoricoStatus(
            Long denunciaId,
            StatusDenuncia statusAnterior,
            StatusDenuncia statusNovo) {

        this.denunciaId = denunciaId;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.dataAlteracao = LocalDateTime.now();
    }

    // Métodos getters
    public Long getDenunciaId() {
        return denunciaId;
    }

    public StatusDenuncia getStatusAnterior() {
        return statusAnterior;
    }

    public StatusDenuncia getStatusNovo() {
        return statusNovo;
    }

    public LocalDateTime getDataAlteracao() {
        return dataAlteracao;
    }
}
