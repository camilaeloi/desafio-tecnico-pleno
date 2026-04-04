package totvs.desafio.totvs.ipaas.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Subtarefa;

import java.util.UUID;

@Repository
public interface SubtarefaRepository extends JpaRepository<Subtarefa, UUID> {

    Page<Subtarefa> findByTarefaId(UUID tarefaId, Pageable pageable);

    Page<Subtarefa> findByTarefaIdAndStatus(UUID tarefaId, StatusTarefa status, Pageable pageable);

    /**
     * Retorna true se existir pelo menos uma subtarefa da tarefa
     * cujo status seja diferente de CONCLUIDA, impedindo a conclusão da tarefa principal.
     */
    boolean existsByTarefaIdAndStatusNot(UUID tarefaId, StatusTarefa status);
}
