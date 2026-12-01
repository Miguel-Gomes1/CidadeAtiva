package br.com.cidadeativa.repository;

import br.com.cidadeativa.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Acessa os usuários no banco via JPA.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca usuário por e-mail ignorando maiúsculas/minúsculas.
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Busca usuário pelo CPF normalizado.
    Optional<Usuario> findByCpf(String cpf);

    // Verifica se o e-mail já existe no banco.
    boolean existsByEmailIgnoreCase(String email);

    // Verifica se o CPF já existe no banco.
    boolean existsByCpf(String cpf);
}