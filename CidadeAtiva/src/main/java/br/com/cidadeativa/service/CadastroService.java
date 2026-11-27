package br.com.cidadeativa.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.com.cidadeativa.dto.CadastroResponse;
import br.com.cidadeativa.dto.LoginResponse;
import br.com.cidadeativa.model.Usuario;


@Service
public class CadastroService {

    private final Map<String, Usuario> usuariosPorEmail = new ConcurrentHashMap<>();
    private final Map<String, Usuario> usuariosPorCpf = new ConcurrentHashMap<>();
    private final AtomicLong proximoId = new AtomicLong(1);
    private final PasswordEncoder passwordEncoder;

    public CadastroService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public synchronized CadastroResponse cadastrar(
        String nome,
        String email,
        String cpf,
        String senha,
        String telefone
        ) {

    if (nome == null || nome.isBlank()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O nome não pode ser vazio."
        );
    }

    String nomeNormalizado = nome.trim();
    String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
    String cpfNormalizado = cpf.replaceAll("\\D", "");

    if (!cpfValido(cpfNormalizado)) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido.");
    }

    if (!senhaDentroDosLimites(senha)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A senha deve ter pelo menos 8 caracteres e no máximo 72 bytes em UTF-8."
        );
    }

    if (usuariosPorEmail.containsKey(emailNormalizado)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email já cadastrado."
        );
    }

    if (usuariosPorCpf.containsKey(cpfNormalizado)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "CPF já cadastrado."
        );
    }

    if (telefone == null || !telefone.matches("\\d{10,11}")) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Telefone inválido. Deve ter DDD e 10 ou 11 números."
        );
    }

    for (Usuario usuarioExistente : usuariosPorEmail.values()) {
        if (usuarioExistente.senhaCorresponde(senha, passwordEncoder)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Senha já cadastrada."
            );
        }
    }

    Usuario usuario = new Usuario(
            nomeNormalizado,
            emailNormalizado,
            cpfNormalizado,
            passwordEncoder.encode(senha),
            telefone
    );

    usuario.setId(proximoId.getAndIncrement());
    usuariosPorEmail.put(emailNormalizado, usuario);
    usuariosPorCpf.put(cpfNormalizado, usuario);

    return new CadastroResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getCpf(),
            usuario.getTelefone()
    );
}

    private boolean cpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }

        int primeiroDigito = calcularDigitoCpf(cpf, 9);
        int segundoDigito = calcularDigitoCpf(cpf, 10);
        return cpf.charAt(9) - '0' == primeiroDigito
                && cpf.charAt(10) - '0' == segundoDigito;
    }

    private int calcularDigitoCpf(String cpf, int quantidadeDigitos) {
        int soma = 0;
        for (int i = 0; i < quantidadeDigitos; i++) {
            soma += (cpf.charAt(i) - '0') * (quantidadeDigitos + 1 - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private boolean senhaDentroDosLimites(String senha) {
        return senha != null
                && senha.length() >= 8
                && senha.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public LoginResponse autenticar(String email, String senha) {
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuariosPorEmail.get(emailNormalizado);

        if (!senhaDentroDosLimites(senha)
                || usuario == null
                || !usuario.senhaCorresponde(senha, passwordEncoder)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
        }

        return new LoginResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail()
        );
    }

    public synchronized void recuperarSenha(String email, String cpf, String novaSenha) {
        if (email == null || email.isBlank() || cpf == null || cpf.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Não foi possível validar os dados informados."
            );
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        String cpfNormalizado = cpf.replaceAll("\\D", "");
        Usuario usuario = usuariosPorEmail.get(emailNormalizado);

        if (usuario == null
                || !cpfValido(cpfNormalizado)
                || !usuario.getCpf().equals(cpfNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Não foi possível validar os dados informados."
            );
        }

        if (!senhaDentroDosLimites(novaSenha)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A nova senha deve ter pelo menos 8 caracteres e no máximo 72 bytes em UTF-8."
            );
        }

        for (Usuario outroUsuario : usuariosPorEmail.values()) {
            if (outroUsuario != usuario
                    && outroUsuario.senhaCorresponde(novaSenha, passwordEncoder)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Essa senha já está sendo usada por outra conta."
                );
            }
        }

        usuario.atualizarSenhaHash(passwordEncoder.encode(novaSenha));
    }
}
