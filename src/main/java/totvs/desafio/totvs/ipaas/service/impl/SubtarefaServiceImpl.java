package totvs.desafio.totvs.ipaas.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public Page<SubtarefaResponse> listarPorTarefa(UUID tarefaId, StatusTarefa status, Pageable pageable) {
        if (!tarefaRepository.existsById(tarefaId)) {
            throw NotFoundException.tarefa(tarefaId);
        }

        Page<Subtarefa> page;
        if (status != null) {
            page = subtarefaRepository.findByTarefaIdAndStatus(tarefaId, status, pageable);
        } else {
            page = subtarefaRepository.findByTarefaId(tarefaId, pageable);
        }

        return page.map(this::toResponse);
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
