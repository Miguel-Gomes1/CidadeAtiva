
package br.com.cidadeativa.service;

import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.model.Prioridade;
import br.com.cidadeativa.model.StatusDenuncia;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
// Informa ao Spring que esta classe pertence à camada
// de serviços e contém regras de negócio da aplicação.
public class DenunciaService {

    // Armazena temporariamente as denúncias em memória.
    // Cada denúncia fica associada ao seu ID.
    private final Map<Long, Denuncia> denuncias =
            new ConcurrentHashMap<>();

    // Gera identificadores sequenciais, começando em 1.
    private final AtomicLong proximoId = new AtomicLong(1);


    // 1. CADASTRAR DENÚNCIA
    public Denuncia registrar(
            String titulo,
            String descricao,
            Prioridade prioridade) {

        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                    "O título é obrigatório.");
        }

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException(
                    "A descrição é obrigatória.");
        }

        if (prioridade == null) {
            throw new IllegalArgumentException(
                    "A prioridade é obrigatória.");
        }

        Denuncia denuncia = new Denuncia(
                titulo.trim(),
                descricao.trim(),
                prioridade
        );

        denuncia.setId(proximoId.getAndIncrement());

        denuncias.put(denuncia.getId(), denuncia);

        return denuncia;
    }


    // 2. LISTAR TODAS AS DENÚNCIAS
    public List<Denuncia> listarTodas() {

        return denuncias.values()
                .stream()
                .sorted(Comparator.comparing(Denuncia::getId))
                .toList();
    }


    // 3. BUSCAR DENÚNCIA PELO ID
    public Optional<Denuncia> buscarPorId(Long id) {

        return Optional.ofNullable(denuncias.get(id));
    }


    // 4. BUSCAR DENÚNCIA PELO PROTOCOLO
    public Optional<Denuncia> buscarPorProtocolo(
            String protocolo) {

        if (protocolo == null || protocolo.isBlank()) {
            return Optional.empty();
        }

        return denuncias.values()
                .stream()
                .filter(denuncia ->
                        denuncia.getProtocolo()
                                .equalsIgnoreCase(
                                        protocolo.trim()))
                .findFirst();
    }


    // 5. ATUALIZAR O STATUS DE UMA DENÚNCIA
    public Denuncia atualizarStatus(
            Long id,
            StatusDenuncia novoStatus) {

        // Verifica se o novo status foi informado.
        if (novoStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O novo status é obrigatório.");
        }

        // Procura a denúncia pelo ID e, caso exista,
        // executa a atualização.
        Denuncia atualizada = denuncias.computeIfPresent(
                id, (chave, denuncia) -> {

                    StatusDenuncia atual =
                            denuncia.getStatus();

                    // Verifica se a mudança é permitida.
                    if (!transicaoPermitida(
                            atual, novoStatus)) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Transição de status não permitida: "
                                        + atual + " -> " + novoStatus);
                    }

                    // Atualiza o status da denúncia.
                    denuncia.setStatus(novoStatus);

                    return denuncia;
                });

        // Caso o ID não exista, retorna erro 404.
        if (atualizada == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Denúncia não encontrada.");
        }

        return atualizada;
    }

    // 6. VALIDAR AS TRANSIÇÕES DE STATUS
    private boolean transicaoPermitida(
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
