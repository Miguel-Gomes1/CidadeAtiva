
package br.com.cidadeativa.dto;

import br.com.cidadeativa.model.StatusDenuncia;
import jakarta.validation.constraints.NotNull;

public class AtualizarStatusRequest {

    @NotNull(message = "O novo status é obrigatório.")
    private StatusDenuncia status;

    public AtualizarStatusRequest() {
    }

    public StatusDenuncia getStatus() {
        return status;
    }

    public void setStatus(StatusDenuncia status) {
        this.status = status;
    }
}
