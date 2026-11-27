package br.com.cidadeativa.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cidadeativa.dto.LoginRequest;
import br.com.cidadeativa.dto.LoginResponse;
import br.com.cidadeativa.service.CadastroService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/login")
public class LoginController {

    private final CadastroService cadastroService;

    public LoginController(CadastroService cadastroService) {
        this.cadastroService = cadastroService;
    }

    @PostMapping
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        return cadastroService.autenticar(
            request.getEmail(),
            request.getSenha());
    }

}
