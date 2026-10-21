package br.com.cidadeativa.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController //Indica que a classe recebe requisições e devolve respostas pela API.
public class StatusController {

    @GetMapping("/api/status") //Define o endereço que responderá a uma requisição GET.
    public Map<String, String> verificarStatus() { //o VerificarStatus é o método executado quando esse endereço é acessado.//
        return Map.of( //Organiza a resposta em pares de chave e valor, convertidos em JSON pelo Spring.
                "sistema", "CidadeAtiva",
                "status", "online",
                "mensagem", "API funcionando corretamente"
        );
    }
}
// testes da rota https http://localhost:8080/api/status//