package totvs.desafio.totvs.ipaas.service;

import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.dto.SubtarefaRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaResponse;

import java.util.List;
import java.util.UUID;

public interface SubtarefaService {

    SubtarefaResponse criar(UUID tarefaId, SubtarefaRequest request);

    List<SubtarefaResponse> listarPorTarefa(UUID tarefaId);

    SubtarefaResponse atualizarStatus(UUID id, StatusTarefa novoStatus);
}
