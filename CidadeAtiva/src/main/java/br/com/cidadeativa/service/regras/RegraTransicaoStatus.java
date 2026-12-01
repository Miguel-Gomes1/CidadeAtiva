
package br.com.cidadeativa.service.regras;

import br.com.cidadeativa.model.StatusDenuncia;

// Classe abstrata que define um comportamento comum
// para a validação de transições de status.
public abstract class RegraTransicaoStatus {
    // Método concreto compartilhado pelas subclasses.
    public final boolean podeAlterar(
            StatusDenuncia statusAtual,
            StatusDenuncia novoStatus) {
        // Impede a validação de estados inexistentes.
        if (statusAtual == null || novoStatus == null) {
            return false;
        }
        // Executa a regra específica da subclasse.
        return transicaoPermitida(
                statusAtual,
                novoStatus
        );
    }
    // Método abstrato que deverá ser implementado
    // por uma classe filha.
    protected abstract boolean transicaoPermitida(
            StatusDenuncia statusAtual,
            StatusDenuncia novoStatus
    );
}
