package br.com.cidadeativa.repository;

import br.com.cidadeativa.model.HistoricoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Acessa o histórico de status das denúncias no banco via JPA.
public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {

    // Lista o histórico da denúncia em ordem de registro.
    List<HistoricoStatus> findByDenunciaIdOrderByIdAsc(Long denunciaId);
}