package totvs.desafio.totvs.ipaas.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Subtarefa;
import totvs.desafio.totvs.ipaas.domain.Tarefa;
import totvs.desafio.totvs.ipaas.dto.SubtarefaRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaResponse;
import totvs.desafio.totvs.ipaas.exception.NotFoundException;
import totvs.desafio.totvs.ipaas.repository.SubtarefaRepository;
import totvs.desafio.totvs.ipaas.repository.TarefaRepository;
import totvs.desafio.totvs.ipaas.service.SubtarefaService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubtarefaServiceImpl implements SubtarefaService {

    private final SubtarefaRepository subtarefaRepository;
    private final TarefaRepository tarefaRepository;

    private SubtarefaResponse toResponse(Subtarefa subtarefa) {
        return new SubtarefaResponse()
                .id(subtarefa.getId())
                .titulo(subtarefa.getTitulo())
                .descricao(subtarefa.getDescricao())
                .status(subtarefa.getStatus())
                .dataCriacao(subtarefa.getDataCriacao())
                .dataConclusao(subtarefa.getDataConclusao())
                .tarefaId(subtarefa.getTarefa().getId());
    }

    @Override
    @Transactional
    public SubtarefaResponse criar(UUID tarefaId, SubtarefaRequest request) {
        Tarefa tarefa = tarefaRepository.findById(tarefaId)
                .orElseThrow(() -> NotFoundException.tarefa(tarefaId));

        Subtarefa subtarefa = Subtarefa.builder()
                .titulo(request.getTitulo())
                .descricao(request.getDescricao())
                .status(StatusTarefa.PENDENTE)
                .tarefa(tarefa)
                .build();

        return toResponse(subtarefaRepository.save(subtarefa));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubtarefaResponse> listarPorTarefa(UUID tarefaId) {
        if (!tarefaRepository.existsById(tarefaId)) {
            throw NotFoundException.tarefa(tarefaId);
        }
        return subtarefaRepository.findByTarefaId(tarefaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public SubtarefaResponse atualizarStatus(UUID id, StatusTarefa novoStatus) {
        Subtarefa subtarefa = subtarefaRepository.findById(id)
                .orElseThrow(() -> NotFoundException.subtarefa(id));

        subtarefa.setStatus(novoStatus);

        if (novoStatus == StatusTarefa.CONCLUIDA) {
            subtarefa.setDataConclusao(LocalDateTime.now());
        } else {
            subtarefa.setDataConclusao(null);
        }

        return toResponse(subtarefaRepository.save(subtarefa));
    }
}
