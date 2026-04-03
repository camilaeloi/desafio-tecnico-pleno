package totvs.desafio.totvs.ipaas.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Tarefa;

import java.util.UUID;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, UUID> {

    Page<Tarefa> findByStatus(StatusTarefa status, Pageable pageable);

    Page<Tarefa> findByUsuarioId(UUID usuarioId, Pageable pageable);

    Page<Tarefa> findByStatusAndUsuarioId(StatusTarefa status, UUID usuarioId, Pageable pageable);
}
