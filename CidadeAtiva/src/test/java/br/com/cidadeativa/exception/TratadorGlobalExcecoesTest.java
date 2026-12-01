
package br.com.cidadeativa.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TratadorGlobalExcecoesTest {

    @Test
    void deveRetornar500SemExporDetalhesInternos() {

        // Simula uma requisição HTTP.
        HttpServletRequest request =
                mock(HttpServletRequest.class);

        when(request.getMethod())
                .thenReturn("GET");

        when(request.getRequestURI())
                .thenReturn("/api/denuncias");

        // Simula um erro inesperado.
        Exception erro = new RuntimeException(
                "Detalhes internos do servidor"
        );

        // Executa o tratamento global.
        TratadorGlobalExcecoes tratador =
                new TratadorGlobalExcecoes();

        ResponseEntity<ProblemDetail> resposta =
                tratador.tratarGeral(erro, request);

        // Verifica se o código retornado é 500.
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                resposta.getStatusCode()
        );

        // Verifica se a mensagem é segura.
        assertNotNull(resposta.getBody());

        assertEquals(
                "Erro interno inesperado no servidor.",
                resposta.getBody().getDetail()
        );

        // Verifica se detalhes internos não são expostos.
        assertFalse(
                resposta.getBody().getDetail()
                        .contains("Detalhes internos")
        );
    }
}
