package br.com.cidadeativa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "Historico_Status")
public class HistoricoStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historico")
    private Long id;

    @Column(name = "denuncia_id_denuncia", nullable = false)
    private Long denunciaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 30)
    private StatusDenuncia statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "novo_status", nullable = false, length = 30)
    private StatusDenuncia statusNovo;

    @Column(name = "data_alteracao", nullable = false)
    private LocalDateTime dataAlteracao;

    // Construtor vazio exigido pelo JPA.
    public HistoricoStatus() {
    }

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
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDenunciaId() {
        return denunciaId;
    }

    public void setDenunciaId(Long denunciaId) {
        this.denunciaId = denunciaId;
    }

    public StatusDenuncia getStatusAnterior() {
        return statusAnterior;
    }

    public void setStatusAnterior(StatusDenuncia statusAnterior) {
        this.statusAnterior = statusAnterior;
    }

    public StatusDenuncia getStatusNovo() {
        return statusNovo;
    }

    public void setStatusNovo(StatusDenuncia statusNovo) {
        this.statusNovo = statusNovo;
    }

    public LocalDateTime getDataAlteracao() {
        return dataAlteracao;
    }

    public void setDataAlteracao(LocalDateTime dataAlteracao) {
        this.dataAlteracao = dataAlteracao;
    }
}