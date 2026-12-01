
package br.com.cidadeativa.service.regras;

import br.com.cidadeativa.model.StatusDenuncia;

// Herda os comportamentos da classe abstrata.
public class RegraTransicaoDenuncia
        extends RegraTransicaoStatus {

    // Implementa a regra abstrata da classe pai.
    @Override
    protected boolean transicaoPermitida(
            StatusDenuncia atual,
            StatusDenuncia novo) {

        return switch (atual) {

            case RECEBIDA ->
                    novo == StatusDenuncia.EM_ANALISE
                            || novo == StatusDenuncia.CANCELADA;

            case EM_ANALISE ->
                    novo == StatusDenuncia.CLASSIFICADA
                            || novo == StatusDenuncia.AGUARDANDO_INFORMACAO
                            || novo == StatusDenuncia.CANCELADA;

            case AGUARDANDO_INFORMACAO ->
                    novo == StatusDenuncia.EM_ANALISE
                            || novo == StatusDenuncia.CANCELADA;

            case CLASSIFICADA ->
                    novo == StatusDenuncia.ENCAMINHADA
                            || novo == StatusDenuncia.CANCELADA;

            case ENCAMINHADA ->
                    novo == StatusDenuncia.EM_ATENDIMENTO
                            || novo == StatusDenuncia.CANCELADA;

            case EM_ATENDIMENTO ->
                    novo == StatusDenuncia.RESOLVIDA
                            || novo == StatusDenuncia.AGUARDANDO_INFORMACAO;

            case RESOLVIDA ->
                    novo == StatusDenuncia.ENCERRADA;

            case ENCERRADA, CANCELADA -> false;
        };
    }
}
