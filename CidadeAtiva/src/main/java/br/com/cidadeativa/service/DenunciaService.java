
package br.com.cidadeativa.service;

import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.model.HistoricoStatus;
import br.com.cidadeativa.model.Prioridade;
import br.com.cidadeativa.model.StatusDenuncia;

import br.com.cidadeativa.service.regras.RegraTransicaoStatus;
import br.com.cidadeativa.service.regras.RegraTransicaoDenuncia;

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
    private final AtomicLong proximoId =
            new AtomicLong(1);

    // Armazena o histórico de cada denúncia.
    // A chave é o ID e o valor é uma lista de alterações.
    private final Map<Long, List<HistoricoStatus>> historicos =
            new ConcurrentHashMap<>();

    // Utiliza a classe abstrata como referência.
    // A implementação concreta define as regras de
    // transição específicas das denúncias.
    private final RegraTransicaoStatus regraTransicao =
            new RegraTransicaoDenuncia();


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

        // Cria uma nova denúncia.
        Denuncia denuncia = new Denuncia(
                titulo.trim(),
                descricao.trim(),
                prioridade
        );

        // Define o identificador da denúncia.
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

        // Armazena a denúncia em memória.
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

                    // Aplica as regras de negócio utilizando
                    // herança e polimorfismo.
                    if (!regraTransicao.podeAlterar(
                            atual, novoStatus)) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Transição de status não permitida: "
                                        + atual + " -> " + novoStatus
                        );
                    }

                    // Atualiza o status da denúncia.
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

        // Verifica se a denúncia existe.
        if (atualizada == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Denúncia não encontrada.");
        }

        return atualizada;
    }


    // 6. CONSULTAR O HISTÓRICO DE UMA DENÚNCIA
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


    // 7. ATUALIZAR OS DADOS DE UMA DENÚNCIA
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

        // Verifica se a denúncia foi encontrada.
        if (atualizada == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Denúncia não encontrada."
            );
        }

        return atualizada;
    }


    // 8. CANCELAR UMA DENÚNCIA (EXCLUSÃO LÓGICA)
    public void cancelarDenuncia(Long id) {

        // Reutiliza a atualização de status existente.
        // Assim, respeitamos as regras de transição
        // e registramos o cancelamento no histórico.
        atualizarStatus(
                id,
                StatusDenuncia.CANCELADA
        );
    }

}
