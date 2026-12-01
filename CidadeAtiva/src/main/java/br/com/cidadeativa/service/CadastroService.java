package br.com.cidadeativa.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.cidadeativa.dto.CadastroResponse;
import br.com.cidadeativa.dto.LoginResponse;
import br.com.cidadeativa.model.Usuario;
import br.com.cidadeativa.repository.UsuarioRepository;


@Service
public class CadastroService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CadastroService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CadastroResponse cadastrar(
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

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email já cadastrado."
            );
        }

        if (usuarioRepository.existsByCpf(cpfNormalizado)) {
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

        Usuario usuario = new Usuario(
                nomeNormalizado,
                emailNormalizado,
                cpfNormalizado,
                passwordEncoder.encode(senha),
                telefone
        );

        try {
            Usuario salvo = usuarioRepository.save(usuario);

            return new CadastroResponse(
                    salvo.getId(),
                    salvo.getNome(),
                    salvo.getEmail(),
                    salvo.getCpf(),
                    salvo.getTelefone()
            );
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email ou CPF já cadastrado."
            );
        }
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
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailNormalizado)
                .orElse(null);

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

    @Transactional
    public void recuperarSenha(String email, String cpf, String novaSenha) {
        if (email == null || email.isBlank() || cpf == null || cpf.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Não foi possível validar os dados informados."
            );
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        String cpfNormalizado = cpf.replaceAll("\\D", "");
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailNormalizado)
                .orElse(null);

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

        usuario.atualizarSenhaHash(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }
}