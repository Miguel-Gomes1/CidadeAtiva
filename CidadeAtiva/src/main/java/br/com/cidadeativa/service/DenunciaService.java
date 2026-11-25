package br.com.cidadeativa.service;

import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.model.Prioridade;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Optional;

@Service //Informa ao Spring que essa classe faz parte da camada de serviços e
        // pode ser utilizada por outros componentes da aplicação.
public class DenunciaService {

    private final Map<Long, Denuncia> denuncias =
            new ConcurrentHashMap<>(); //Guarda temporariamente as denúncias em memória, associando cada uma ao seu identificador.

    private final AtomicLong proximoId = new AtomicLong(1); //Gera identificadores numéricos sequenciais, começando em 1

    public Denuncia registrar(
            String titulo,
            String descricao,
            Prioridade prioridade) {

        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                    "O título é obrigatório."
            );
        }

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException(
                    "A descrição é obrigatória."
            );
        }

        if (prioridade == null) {
            throw new IllegalArgumentException(
                    "A prioridade é obrigatória."
            );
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

    public List<Denuncia> listarTodas() {
        return denuncias.values()
                .stream()
                .sorted(Comparator.comparing(Denuncia::getId))
                .toList();
    }

    public Optional<Denuncia> buscarPorId(Long id) {
        return Optional.ofNullable(denuncias.get(id));
    }

    public Optional<Denuncia> buscarPorProtocolo(
            String protocolo) {

        if (protocolo == null || protocolo.isBlank()) {
            return Optional.empty();
        }

        return denuncias.values()
                .stream()
                .filter(denuncia ->
                        denuncia.getProtocolo()
                                .equalsIgnoreCase(protocolo.trim()))
                .findFirst();
    }
}