package br.com.cidadeativa.controller;

import br.com.cidadeativa.dto.DenunciaRequest;
import br.com.cidadeativa.model.Denuncia;
import br.com.cidadeativa.service.DenunciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController //Informa ao Spring que a classe recebe requisições da API e retorna dados, como JSON.
@RequestMapping("/api/denuncias") //Define o endereço-base dos endpoints.
public class DenunciaController {

    private final DenunciaService denunciaService;

    public DenunciaController(DenunciaService denunciaService) {
        this.denunciaService = denunciaService;
    }

    @PostMapping //Define o endpoint que recebe uma nova denúncia.
    @ResponseStatus(HttpStatus.CREATED) //Define o status HTTP quando o cadastro é concluído.
    public Denuncia registrar(
            @Valid @RequestBody DenunciaRequest request) {//Converte o JSON recebido em um objeto

        return denunciaService.registrar(
                request.getTitulo(),
                request.getDescricao(),
                request.getPrioridade()
        );
    }

    @GetMapping //Define o endpoint que lista as denúncias registradas.
    public List<Denuncia> listarTodas() {
        return denunciaService.listarTodas();
    }

    @GetMapping("/{id}")
    public Denuncia buscarPorId(
            @PathVariable("id") Long id) {

        return denunciaService.buscarPorId(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Denúncia não encontrada."));
    }

    @GetMapping("/protocolo/{protocolo}")
    public Denuncia buscarPorProtocolo(
            @PathVariable("protocolo") String protocolo) {

        return denunciaService.buscarPorProtocolo(protocolo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Protocolo não encontrado."));
    }

}
