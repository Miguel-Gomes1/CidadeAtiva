
package br.com.cidadeativa.service;

import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.model.HistoricoStatus;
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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DenunciaService {

    // Armazena temporariamente as denúncias em memória.
    // Cada denúncia fica associada ao seu ID.
    private final Map<Long, Denuncia> denuncias =
            new ConcurrentHashMap<>();

    // Gera IDs sequenciais para as denúncias.
    private final AtomicLong proximoId = new AtomicLong(1);

    // Armazena o histórico de cada denúncia.
    // A chave é o ID e o valor é uma lista de alterações.
    private final Map<Long, List<HistoricoStatus>> historicos =
            new ConcurrentHashMap<>();


    // 1. CADASTRAR UMA DENÚNCIA
    public Denuncia registrar(
            String titulo,
            String descricao,
            Prioridade prioridade) {

        // Valida os dados recebidos.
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

        // Cria a denúncia.
        Denuncia denuncia = new Denuncia(
                titulo.trim(),
                descricao.trim(),
                prioridade
        );

        // Define o identificador.
        denuncia.setId(proximoId.getAndIncrement());

        // Cria uma lista para o histórico inicial.
        List<HistoricoStatus> historicoInicial =
                new CopyOnWriteArrayList<>();

        // Registra o primeiro status da denúncia.
        historicoInicial.add(
                new HistoricoStatus(
                        denuncia.getId(),
                        null,
                        denuncia.getStatus()
                )
        );

        // Associa o histórico ao ID da denúncia.
        historicos.put(
                denuncia.getId(),
                historicoInicial
        );

        // Armazena a denúncia.
        denuncias.put(
                denuncia.getId(),
                denuncia
        );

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

        return Optional.ofNullable(
                denuncias.get(id)
        );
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


    // 5. ATUALIZAR O STATUS DA DENÚNCIA
    public Denuncia atualizarStatus(
            Long id,
            StatusDenuncia novoStatus) {

        // Verifica se o novo status foi informado.
        if (novoStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O novo status é obrigatório.");
        }

        // Localiza a denúncia e atualiza se ela existir.
        Denuncia atualizada = denuncias.computeIfPresent(
                id, (chave, denuncia) -> {

                    // Obtém o status antes da alteração.
                    StatusDenuncia atual =
                            denuncia.getStatus();

                    // Verifica se a transição é válida.
                    if (!transicaoPermitida(atual, novoStatus)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Transição de status não permitida: "
                                        + atual + " -> " + novoStatus);
                    }

                    // Atualiza o status.
                    denuncia.setStatus(novoStatus);

                    // Registra a alteração no histórico.
                    historicos.computeIfAbsent(
                            id,
                            idHistorico ->
                                    new CopyOnWriteArrayList<>()
                    ).add(
                            new HistoricoStatus(
                                    id,
                                    atual,
                                    novoStatus
                            )
                    );

                    return denuncia;
                });

        // Verifica se a denúncia foi encontrada.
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


    // 7. CONSULTAR O HISTÓRICO DE UMA DENÚNCIA
    public List<HistoricoStatus> listarHistorico(Long id) {

        // Verifica se a denúncia existe.
        if (!denuncias.containsKey(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Denúncia não encontrada."
            );
        }

        // Retorna uma cópia não modificável do histórico.
        return List.copyOf(
                historicos.getOrDefault(
                        id,
                        List.of()
                )
        );
    }

    // 8. ATUALIZAR OS DADOS DE UMA DENÚNCIA
    public Denuncia atualizarDados(
            Long id,
            String titulo,
            String descricao,
            Prioridade prioridade) {

        // Valida o título informado.
        if (titulo == null || titulo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O título é obrigatório."
            );
        }

        // Valida a descrição informada.
        if (descricao == null || descricao.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A descrição é obrigatória."
            );
        }

        // Valida a prioridade informada.
        if (prioridade == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A prioridade é obrigatória."
            );
        }

        // Procura a denúncia e modifica seus dados.
        Denuncia atualizada = denuncias.computeIfPresent(
                id, (chave, denuncia) -> {

                    denuncia.setTitulo(titulo.trim());
                    denuncia.setDescricao(descricao.trim());
                    denuncia.setPrioridade(prioridade);

                    return denuncia;
                }
        );

        // Verifica se a denúncia existe.
        if (atualizada == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Denúncia não encontrada."
            );
        }

        return atualizada;
    }

}
