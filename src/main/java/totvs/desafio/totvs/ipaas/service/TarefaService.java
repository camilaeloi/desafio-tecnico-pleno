package totvs.desafio.totvs.ipaas.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.dto.TarefaRequest;
import totvs.desafio.totvs.ipaas.dto.TarefaResponse;

import java.util.UUID;

public interface TarefaService {

    TarefaResponse criar(TarefaRequest request);

    Page<TarefaResponse> listar(StatusTarefa status, UUID usuarioId, Pageable pageable);

    TarefaResponse atualizarStatus(UUID id, StatusTarefa novoStatus);
}
