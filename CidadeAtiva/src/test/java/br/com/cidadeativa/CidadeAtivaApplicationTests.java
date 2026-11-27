package br.com.cidadeativa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import br.com.cidadeativa.dto.CadastroResponse;
import br.com.cidadeativa.service.CadastroService;

@SpringBootTest
class CidadeAtivaApplicationTests {

    @Autowired
    private CadastroService cadastroService;

    @Test
    void contextLoads() {
    }

    @Test
    void cadastraUsuarioComCpfEEmailNormalizados() {
        CadastroResponse resposta = cadastroService.cadastrar(
                " teste",
                "cidadao@exemplo.com ",
                "529.982.247-25",
                "CidadeAtiva123!",
                "11987654321"
        );

        assertEquals("cidadao@exemplo.com", resposta.getEmail());
        assertEquals("52998224725", resposta.getCpf());
        assertEquals("teste", resposta.getNome());
    }

    @Test
    void rejeitaCpfInvalido() {
        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> cadastroService.cadastrar(
                        "Outro Usuário",
                        "outro@exemplo.com",
                        "111.111.111-11",
                        "CidadeAtiva123!",
                        "11987654321"
                )
        );

        assertEquals(400, erro.getStatusCode().value());
    }

    @Test
    void recuperaSenhaQuandoEmailECpfCorrespondem() {
        cadastroService.cadastrar(
                "Pessoa Recuperacao",
                "recuperacao@exemplo.com",
                "111.444.777-35",
                "SenhaAntiga987!",
                "11987654321"
        );

        cadastroService.recuperarSenha(
                " RECUPERACAO@EXEMPLO.COM ",
                "11144477735",
                "SenhaNova987!"
        );

        assertEquals(
                "recuperacao@exemplo.com",
                cadastroService.autenticar(
                        "recuperacao@exemplo.com",
                        "SenhaNova987!"
                ).getEmail()
        );

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> cadastroService.autenticar(
                        "recuperacao@exemplo.com",
                        "SenhaAntiga987!"
                )
        );
        assertEquals(401, erro.getStatusCode().value());
    }

    @Test
    void naoRecuperaSenhaQuandoCpfNaoCorrespondeAoEmail() {
        cadastroService.cadastrar(
                "Outra Pessoa",
                "outra-recuperacao@exemplo.com",
                "935.411.347-80",
                "SenhaDiferente987!",
                "21987654321"
        );

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> cadastroService.recuperarSenha(
                        "outra-recuperacao@exemplo.com",
                        "529.982.247-25",
                        "SenhaNova456!"
                )
        );

        assertEquals(400, erro.getStatusCode().value());
    }

    @Test
    void aceitaExatamente72BytesERejeitaMaisNoCadastroERecuperacao() {
        String senhaCadastro72Bytes = "á".repeat(36);
        String senhaNova72Bytes = "ç".repeat(36);
        String senha73Bytes = "a".repeat(71) + "á";

        cadastroService.cadastrar(
                "Teste Limite Bytes",
                "limite-bytes@exemplo.com",
                "123.456.789-09",
                senhaCadastro72Bytes,
                "31987654321"
        );

        ResponseStatusException cadastroErro = assertThrows(
                ResponseStatusException.class,
                () -> cadastroService.cadastrar(
                        "Teste Limite Bytes",
                        "limite-bytes@exemplo.com",
                        "123.456.789-09",
                        senha73Bytes,
                        "31987654321"
                )
        );
        assertEquals(400, cadastroErro.getStatusCode().value());

        cadastroService.recuperarSenha(
                "limite-bytes@exemplo.com",
                "12345678909",
                senhaNova72Bytes
        );
        assertEquals(
                "limite-bytes@exemplo.com",
                cadastroService.autenticar(
                        "limite-bytes@exemplo.com",
                        senhaNova72Bytes
                ).getEmail()
        );

        ResponseStatusException recuperacaoErro = assertThrows(
                ResponseStatusException.class,
                () -> cadastroService.recuperarSenha(
                        "limite-bytes@exemplo.com",
                        "12345678909",
                        senha73Bytes
                )
        );
        assertEquals(400, recuperacaoErro.getStatusCode().value());
    }
}
