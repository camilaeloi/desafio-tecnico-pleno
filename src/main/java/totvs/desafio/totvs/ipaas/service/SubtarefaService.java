package totvs.desafio.totvs.ipaas.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.dto.SubtarefaRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaResponse;

import java.util.UUID;

public interface SubtarefaService {

    SubtarefaResponse criar(UUID tarefaId, SubtarefaRequest request);

    Page<SubtarefaResponse> listarPorTarefa(UUID tarefaId, StatusTarefa status, Pageable pageable);

    SubtarefaResponse atualizarStatus(UUID id, StatusTarefa novoStatus);
}
