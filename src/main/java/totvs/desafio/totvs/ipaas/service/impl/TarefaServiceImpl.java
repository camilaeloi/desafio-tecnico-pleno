package totvs.desafio.totvs.ipaas.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Tarefa;
import totvs.desafio.totvs.ipaas.domain.Usuario;
import totvs.desafio.totvs.ipaas.dto.TarefaRequest;
import totvs.desafio.totvs.ipaas.dto.TarefaResponse;
import totvs.desafio.totvs.ipaas.exception.BusinessException;
import totvs.desafio.totvs.ipaas.exception.NotFoundException;
import totvs.desafio.totvs.ipaas.repository.SubtarefaRepository;
import totvs.desafio.totvs.ipaas.repository.TarefaRepository;
import totvs.desafio.totvs.ipaas.service.TarefaService;
import totvs.desafio.totvs.ipaas.service.UsuarioService;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TarefaServiceImpl implements TarefaService {

    private final TarefaRepository tarefaRepository;
    private final SubtarefaRepository subtarefaRepository;
    private final UsuarioService usuarioService;

    private TarefaResponse toResponse(Tarefa tarefa) {
        return new TarefaResponse()
                .id(tarefa.getId())
                .titulo(tarefa.getTitulo())
                .descricao(tarefa.getDescricao())
                .status(tarefa.getStatus())
                .dataCriacao(tarefa.getDataCriacao())
                .dataConclusao(tarefa.getDataConclusao())
                .usuarioId(tarefa.getUsuario().getId());
    }

    @Override
    @Transactional
    public TarefaResponse criar(TarefaRequest request) {
        Usuario usuario = usuarioService.buscarEntidadePorId(request.getUsuarioId());

        Tarefa tarefa = Tarefa.builder()
                .titulo(request.getTitulo())
                .descricao(request.getDescricao())
                .status(StatusTarefa.PENDENTE)
                .usuario(usuario)
                .build();

        return toResponse(tarefaRepository.save(tarefa));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponse> listar(StatusTarefa status, UUID usuarioId, Pageable pageable) {
        Page<Tarefa> page;

        if (status != null && usuarioId != null) {
            page = tarefaRepository.findByStatusAndUsuarioId(status, usuarioId, pageable);
        } else if (status != null) {
            page = tarefaRepository.findByStatus(status, pageable);
        } else if (usuarioId != null) {
            page = tarefaRepository.findByUsuarioId(usuarioId, pageable);
        } else {
            page = tarefaRepository.findAll(pageable);
        }

        return page.map(this::toResponse);
    }

    @Override
    @Transactional
    public TarefaResponse atualizarStatus(UUID id, StatusTarefa novoStatus) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> NotFoundException.tarefa(id));

        if (novoStatus == StatusTarefa.CONCLUIDA) {
            boolean temSubtarefasNaoConcluidas = subtarefaRepository
                    .existsByTarefaIdAndStatusNot(id, StatusTarefa.CONCLUIDA);

            if (temSubtarefasNaoConcluidas) {
                throw new BusinessException(
                        "A tarefa não pode ser concluída pois possui subtarefas não concluídas."
                );
            }
            tarefa.setDataConclusao(LocalDateTime.now());
        } else {
            tarefa.setDataConclusao(null);
        }

        tarefa.setStatus(novoStatus);
        return toResponse(tarefaRepository.save(tarefa));
    }
}
