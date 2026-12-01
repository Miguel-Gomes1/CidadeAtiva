package br.com.cidadeativa.repository;

import br.com.cidadeativa.model.Denuncia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Acessa a tabela de denúncias no banco via JPA.
public interface DenunciaRepository extends JpaRepository<Denuncia, Long> {

    // Busca denúncia pelo protocolo ignorando maiúsculas/minúsculas.
    Optional<Denuncia> findByProtocoloIgnoreCase(String protocolo);
}