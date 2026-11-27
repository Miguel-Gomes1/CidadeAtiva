package br.com.cidadeativa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.cidadeativa.dto.CadastroRequest;
import br.com.cidadeativa.dto.CadastroResponse;
import br.com.cidadeativa.service.CadastroService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cadastros")
public class CadastroController {

    private final CadastroService cadastroService;

    public CadastroController(CadastroService cadastroService) {
        this.cadastroService = cadastroService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CadastroResponse cadastrar(@Valid @RequestBody CadastroRequest request) {
        return cadastroService.cadastrar(
                request.getNome(),
                request.getEmail(),
                request.getCpf(),
                request.getSenha(),
                request.getTelefone()

        );
    }
}
