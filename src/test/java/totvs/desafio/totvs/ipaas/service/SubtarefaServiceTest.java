package totvs.desafio.totvs.ipaas.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Subtarefa;
import totvs.desafio.totvs.ipaas.domain.Tarefa;
import totvs.desafio.totvs.ipaas.domain.Usuario;
import totvs.desafio.totvs.ipaas.dto.SubtarefaRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaResponse;
import totvs.desafio.totvs.ipaas.exception.NotFoundException;
import totvs.desafio.totvs.ipaas.repository.SubtarefaRepository;
import totvs.desafio.totvs.ipaas.repository.TarefaRepository;
import totvs.desafio.totvs.ipaas.service.impl.SubtarefaServiceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SubtarefaService – Testes Unitários")
class SubtarefaServiceTest {

    @Mock SubtarefaRepository subtarefaRepository;
    @Mock TarefaRepository tarefaRepository;

    @InjectMocks
    SubtarefaServiceImpl subtarefaService;

    private Tarefa tarefa() {
        Usuario u = Usuario.builder().id(UUID.randomUUID()).nome("Teste").email("t@t.com").build();
        return Tarefa.builder()
                .id(UUID.randomUUID())
                .titulo("Tarefa Pai")
                .status(StatusTarefa.PENDENTE)
                .usuario(u)
                .build();
    }

    private Subtarefa subtarefa(Tarefa tarefa, StatusTarefa status) {
        Subtarefa s = Subtarefa.builder()
                .id(UUID.randomUUID())
                .titulo("Sub Teste")
                .status(status)
                .tarefa(tarefa)
                .build();
        s.setDataCriacao(LocalDateTime.now());
        return s;
    }

    @Test
    @DisplayName("criar() deve retornar DTO quando tarefa existe")
    void criar_tarefaValida_retornaDTO() {
        Tarefa t = tarefa();
        var request = new SubtarefaRequest("Subtarefa");
        Subtarefa saved = subtarefa(t, StatusTarefa.PENDENTE);

        when(tarefaRepository.findById(t.getId())).thenReturn(Optional.of(t));
        when(subtarefaRepository.save(any())).thenReturn(saved);

        SubtarefaResponse result = subtarefaService.criar(t.getId(), request);

        assertThat(result.getTarefaId()).isEqualTo(t.getId());
        assertThat(result.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
    }

    @Test
    @DisplayName("criar() deve lançar NotFoundException quando tarefa inexistente")
    void criar_tarefaInexistente_lancaException() {
        UUID tarefaId = UUID.randomUUID();
        when(tarefaRepository.findById(tarefaId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subtarefaService.criar(tarefaId, new SubtarefaRequest("Sub")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("listarPorTarefa() deve retornar lista de DTOs")
    void listarPorTarefa_tarefaExistente_retornaLista() {
        Tarefa t = tarefa();
        when(tarefaRepository.existsById(t.getId())).thenReturn(true);
        when(subtarefaRepository.findByTarefaId(t.getId()))
                .thenReturn(List.of(subtarefa(t, StatusTarefa.PENDENTE)));

        List<SubtarefaResponse> result = subtarefaService.listarPorTarefa(t.getId());

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("listarPorTarefa() deve lançar NotFoundException quando tarefa inexistente")
    void listarPorTarefa_tarefaInexistente_lancaException() {
        UUID tarefaId = UUID.randomUUID();
        when(tarefaRepository.existsById(tarefaId)).thenReturn(false);

        assertThatThrownBy(() -> subtarefaService.listarPorTarefa(tarefaId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("atualizarStatus() para CONCLUIDA deve preencher dataConclusao")
    void atualizarStatus_paraConcluida_preencheDataConclusao() {
        Tarefa t = tarefa();
        Subtarefa s = subtarefa(t, StatusTarefa.EM_ANDAMENTO);
        when(subtarefaRepository.findById(s.getId())).thenReturn(Optional.of(s));
        when(subtarefaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SubtarefaResponse result = subtarefaService.atualizarStatus(s.getId(), StatusTarefa.CONCLUIDA);

        assertThat(result.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(result.getDataConclusao()).isNotNull();
    }

    @Test
    @DisplayName("atualizarStatus() para EM_ANDAMENTO deve limpar dataConclusao")
    void atualizarStatus_paraEmAndamento_limpaDataConclusao() {
        Tarefa t = tarefa();
        Subtarefa s = subtarefa(t, StatusTarefa.CONCLUIDA);
        s.setDataConclusao(LocalDateTime.now());
        when(subtarefaRepository.findById(s.getId())).thenReturn(Optional.of(s));
        when(subtarefaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SubtarefaResponse result = subtarefaService.atualizarStatus(s.getId(), StatusTarefa.EM_ANDAMENTO);

        assertThat(result.getDataConclusao()).isNull();
    }

    @Test
    @DisplayName("atualizarStatus() deve lançar NotFoundException quando subtarefa inexistente")
    void atualizarStatus_subtarefaInexistente_lancaException() {
        UUID id = UUID.randomUUID();
        when(subtarefaRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subtarefaService.atualizarStatus(id, StatusTarefa.EM_ANDAMENTO))
                .isInstanceOf(NotFoundException.class);
    }
}
