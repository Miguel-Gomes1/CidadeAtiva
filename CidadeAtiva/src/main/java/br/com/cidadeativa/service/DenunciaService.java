package br.com.cidadeativa.service;

import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.model.HistoricoStatus;
import br.com.cidadeativa.model.Prioridade;
import br.com.cidadeativa.model.StatusDenuncia;
import br.com.cidadeativa.repository.DenunciaRepository;
import br.com.cidadeativa.repository.HistoricoStatusRepository;

import br.com.cidadeativa.service.regras.RegraTransicaoStatus;
import br.com.cidadeativa.service.regras.RegraTransicaoDenuncia;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DenunciaService {

    // Repositórios JPA para persistir denúncias e histórico no banco.
    private final DenunciaRepository denunciaRepository;
    private final HistoricoStatusRepository historicoStatusRepository;

    // Utiliza a classe abstrata como referência.
    // A implementação concreta define as regras de
    // transição específicas das denúncias.
    private final RegraTransicaoStatus regraTransicao =
            new RegraTransicaoDenuncia();

    public DenunciaService(
            DenunciaRepository denunciaRepository,
            HistoricoStatusRepository historicoStatusRepository) {
        this.denunciaRepository = denunciaRepository;
        this.historicoStatusRepository = historicoStatusRepository;
    }


    // 1. CADASTRAR UMA DENÚNCIA
    @Transactional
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

        // Salva no banco para obter o ID gerado pelo SQL Server.
        Denuncia salva = denunciaRepository.save(denuncia);

        // Registra o primeiro status da denúncia no histórico.
        historicoStatusRepository.save(
                new HistoricoStatus(
                        salva.getId(),
                        null,
                        salva.getStatus()
                )
        );

        return salva;
    }


    // 2. LISTAR TODAS AS DENÚNCIAS
    public List<Denuncia> listarTodas() {

        return denunciaRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Denuncia::getId))
                .toList();
    }


    // 3. BUSCAR DENÚNCIA PELO ID
    public Optional<Denuncia> buscarPorId(Long id) {

        return denunciaRepository.findById(id);
    }


    // 4. BUSCAR DENÚNCIA PELO PROTOCOLO
    public Optional<Denuncia> buscarPorProtocolo(
            String protocolo) {

        if (protocolo == null || protocolo.isBlank()) {
            return Optional.empty();
        }

        return denunciaRepository.findByProtocoloIgnoreCase(protocolo.trim());
    }


    // 5. ATUALIZAR O STATUS DA DENÚNCIA
    @Transactional
    public Denuncia atualizarStatus(
            Long id,
            StatusDenuncia novoStatus) {

        // Verifica se o novo status foi informado.
        if (novoStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O novo status é obrigatório.");
        }

        // Busca a denúncia no banco ou retorna 404.
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Denúncia não encontrada."));

        // Obtém o status antes da alteração.
        StatusDenuncia atual = denuncia.getStatus();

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
        Denuncia atualizada = denunciaRepository.save(denuncia);

        // Registra a alteração no histórico.
        historicoStatusRepository.save(
                new HistoricoStatus(
                        id,
                        atual,
                        novoStatus
                )
        );

        return atualizada;
    }


    // 6. CONSULTAR O HISTÓRICO DE UMA DENÚNCIA
    public List<HistoricoStatus> listarHistorico(Long id) {

        // Verifica se a denúncia existe.
        if (!denunciaRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Denúncia não encontrada."
            );
        }

        // Retorna uma cópia não modificável do histórico.
        return List.copyOf(
                historicoStatusRepository.findByDenunciaIdOrderByIdAsc(id)
        );
    }


    // 7. ATUALIZAR OS DADOS DE UMA DENÚNCIA
    @Transactional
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

        // Busca a denúncia e modifica seus dados.
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Denúncia não encontrada."
                ));

        denuncia.setTitulo(titulo.trim());
        denuncia.setDescricao(descricao.trim());
        denuncia.setPrioridade(prioridade);

        return denunciaRepository.save(denuncia);
    }


    // 8. CANCELAR UMA DENÚNCIA (EXCLUSÃO LÓGICA)
    @Transactional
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