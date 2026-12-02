
package br.com.cidadeativa.controller;

import br.com.cidadeativa.dto.DenunciaRequest;
import br.com.cidadeativa.dto.AtualizarStatusRequest;
import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.service.DenunciaService;
import jakarta.validation.Valid;
import br.com.cidadeativa.model.HistoricoStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Informa ao Spring que esta classe recebe requisições
// HTTP e retorna as respostas da API, geralmente em JSON.
@RestController

// Define o endereço-base de todos os endpoints.
@RequestMapping("/api/denuncias")

public class DenunciaController {

    // Referência ao serviço responsável pelas regras de negócio.
    private final DenunciaService denunciaService;

    // Injeção de dependência pelo construtor.
    public DenunciaController(DenunciaService denunciaService) {
        this.denunciaService = denunciaService;
    }

    // 1. CADASTRAR UMA NOVA DENÚNCIA
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Denuncia registrar(
            @Valid @RequestBody DenunciaRequest request) {
        return denunciaService.registrar(
                request.getTitulo(),
                request.getDescricao(),
                request.getPrioridade()
        );
    }

    // 2. LISTAR TODAS AS DENÚNCIAS
    @GetMapping
    public List<Denuncia> listarTodas() {
        return denunciaService.listarTodas();
    }

    // 3. BUSCAR UMA DENÚNCIA PELO ID
    @GetMapping("/{id}")
    public Denuncia buscarPorId(
            @PathVariable("id") Long id) {
        return denunciaService.buscarPorId(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Denúncia não encontrada."
                        )
                );
    }

    // 4. BUSCAR UMA DENÚNCIA PELO PROTOCOLO
    @GetMapping("/protocolo/{protocolo}")
    public Denuncia buscarPorProtocolo(
            @PathVariable("protocolo") String protocolo) {
        return denunciaService.buscarPorProtocolo(protocolo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Protocolo não encontrado."
                        )
                );
    }

    // 5. ATUALIZAR O STATUS DE UMA DENÚNCIA
    @PatchMapping("/{id}/status")
    public Denuncia atualizarStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody AtualizarStatusRequest request) {
        return denunciaService.atualizarStatus(
                id,
                request.getStatus()
        );
    }

    // 6. CONSULTAR O HISTÓRICO DE UMA DENÚNCIA
    @GetMapping("/{id}/historico")
    public List<HistoricoStatus> listarHistorico(
            @PathVariable("id") Long id) {
        return denunciaService.listarHistorico(id);
    }

    // 7. ATUALIZAR OS DADOS DE UMA DENÚNCIA
    @PutMapping("/{id}")
    public Denuncia atualizarDados(
            @PathVariable("id") Long id,
            @Valid @RequestBody DenunciaRequest request) {
        return denunciaService.atualizarDados(
                id,
                request.getTitulo(),
                request.getDescricao(),
                request.getPrioridade()
        );
    }

    // 8. CANCELAR UMA DENÚNCIA
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarDenuncia(
            @PathVariable("id") Long id) {
        denunciaService.cancelarDenuncia(id);
    }

}
