package br.com.cidadeativa.controller;

import br.com.cidadeativa.dto.RecuperarSenhaRequest;
import br.com.cidadeativa.service.CadastroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping ("/api/senha")
public class RecuperacaoSenhaController {

    private final CadastroService cadastroService;

    public RecuperacaoSenhaController(CadastroService cadastroService) {
        this.cadastroService = cadastroService;
    }

    @PostMapping("/recuperar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recuperarSenha(@Valid @RequestBody RecuperarSenhaRequest request) {
        cadastroService.recuperarSenha(
            request.getEmail(),
            request.getCpf(),
            request.getNovaSenha()
        );
    }
}
