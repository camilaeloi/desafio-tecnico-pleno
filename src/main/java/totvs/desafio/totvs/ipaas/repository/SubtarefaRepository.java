package totvs.desafio.totvs.ipaas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Subtarefa;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubtarefaRepository extends JpaRepository<Subtarefa, UUID> {

    List<Subtarefa> findByTarefaId(UUID tarefaId);

    /**
     * Retorna true se existir pelo menos uma subtarefa da tarefa
     * cujo status seja diferente de CONCLUIDA, impedindo a conclusão da tarefa principal.
     */
    boolean existsByTarefaIdAndStatusNot(UUID tarefaId, StatusTarefa status);
}
