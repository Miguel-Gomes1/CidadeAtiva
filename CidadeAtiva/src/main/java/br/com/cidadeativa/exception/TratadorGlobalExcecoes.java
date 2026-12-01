
package br.com.cidadeativa.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;

@RestControllerAdvice
public class TratadorGlobalExcecoes {

    private static final Logger log =
            LoggerFactory.getLogger(
                    TratadorGlobalExcecoes.class);

    // 1. ERROS DEFINIDOS PELAS REGRAS DA API
    // Preserva códigos como 400, 404 e 409.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> tratarStatus(
            ResponseStatusException ex,
            HttpServletRequest request) {

        String mensagem = ex.getReason() != null
                ? ex.getReason()
                : "Não foi possível concluir a requisição.";

        return responder(
                ex.getStatusCode(),
                mensagem,
                request
        );
    }

    // 2. ERROS DE VALIDAÇÃO DO @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> tratarValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getField()
                        + ": " + erro.getDefaultMessage())
                .findFirst()
                .orElse("Dados inválidos.");

        return responder(
                HttpStatus.BAD_REQUEST,
                mensagem,
                request
        );
    }

    // 3. JSON INVÁLIDO OU CAMPO COM TIPO INCORRETO
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> tratarJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return responder(
                HttpStatus.BAD_REQUEST,
                "JSON inválido ou valor incompatível.",
                request
        );
    }

    // 4. PARÂMETRO DE URL INVÁLIDO
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tratarParametro(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return responder(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido: " + ex.getName(),
                request
        );
    }

    // 5. ARGUMENTOS INVÁLIDOS NAS REGRAS DE NEGÓCIO
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> tratarArgumento(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        return responder(
                HttpStatus.BAD_REQUEST,
                ex.getMessage() != null
                        ? ex.getMessage()
                        : "Argumento inválido.",
                request
        );
    }

    // 6. OUTRAS EXCEÇÕES
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> tratarGeral(
            Exception ex,
            HttpServletRequest request) {

        // Preserva os erros HTTP reconhecidos pelo Spring,
        // como 404 e 405, em vez de transformá-los em 500.
        if (ex instanceof ErrorResponse erroHttp) {

            HttpStatusCode status =
                    erroHttp.getStatusCode();

            if (status.is4xxClientError()) {

                ProblemDetail problema =
                        erroHttp.getBody();

                problema.setInstance(
                        URI.create(request.getRequestURI()));

                return ResponseEntity
                        .status(status)
                        .headers(erroHttp.getHeaders())
                        .body(problema);
            }
        }

        // Registra a falha no console do servidor.
        log.error(
                "Erro inesperado na requisição {} {}",
                request.getMethod(),
                request.getRequestURI(),
                ex
        );

        // Não expõe detalhes internos ao usuário.
        return responder(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno inesperado no servidor.",
                request
        );
    }

    // 7. PADRONIZA A RESPOSTA DE ERRO
    private ResponseEntity<ProblemDetail> responder(
            HttpStatusCode status,
            String mensagem,
            HttpServletRequest request) {

        ProblemDetail problema =
                ProblemDetail.forStatusAndDetail(
                        status,
                        mensagem
                );

        problema.setInstance(
                URI.create(request.getRequestURI()));

        return ResponseEntity
                .status(status)
                .body(problema);
    }
}
