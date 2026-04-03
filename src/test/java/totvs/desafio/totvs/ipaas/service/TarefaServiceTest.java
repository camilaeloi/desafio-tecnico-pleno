package totvs.desafio.totvs.ipaas.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.domain.Tarefa;
import totvs.desafio.totvs.ipaas.domain.Usuario;
import totvs.desafio.totvs.ipaas.dto.TarefaRequest;
import totvs.desafio.totvs.ipaas.dto.TarefaResponse;
import totvs.desafio.totvs.ipaas.exception.BusinessException;
import totvs.desafio.totvs.ipaas.exception.NotFoundException;
import totvs.desafio.totvs.ipaas.repository.SubtarefaRepository;
import totvs.desafio.totvs.ipaas.repository.TarefaRepository;
import totvs.desafio.totvs.ipaas.service.impl.TarefaServiceImpl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TarefaService – Testes Unitários")
class TarefaServiceTest {

    @Mock TarefaRepository tarefaRepository;
    @Mock SubtarefaRepository subtarefaRepository;
    @Mock UsuarioService usuarioService;

    @InjectMocks
    TarefaServiceImpl tarefaService;

    private Usuario usuario() {
        return Usuario.builder().id(UUID.randomUUID()).nome("Teste").email("t@t.com").build();
    }

    private Tarefa tarefa(StatusTarefa status) {
        Usuario u = usuario();
        Tarefa t = Tarefa.builder()
                .id(UUID.randomUUID())
                .titulo("Tarefa Teste")
                .status(status)
                .usuario(u)
                .build();
        t.setDataCriacao(LocalDateTime.now());
        return t;
    }

    @Test
    @DisplayName("criar() deve retornar DTO quando usuário existe")
    void criar_usuarioValido_retornaDTO() {
        Usuario u = usuario();
        var request = new TarefaRequest("Nova Tarefa", u.getId());
        Tarefa saved = tarefa(StatusTarefa.PENDENTE);

        when(usuarioService.buscarEntidadePorId(u.getId())).thenReturn(u);
        when(tarefaRepository.save(any())).thenReturn(saved);

        TarefaResponse result = tarefaService.criar(request);
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("criar() deve lançar NotFoundException quando usuário inexistente")
    void criar_usuarioInexistente_lancaException() {
        UUID userId = UUID.randomUUID();
        var request = new TarefaRequest("Tarefa", userId);
        when(usuarioService.buscarEntidadePorId(userId)).thenThrow(NotFoundException.usuario(userId));

        assertThatThrownBy(() -> tarefaService.criar(request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("atualizarStatus() para CONCLUIDA deve lançar BusinessException se há subtarefas não-concluídas")
    void atualizarStatus_paraConcluidaComSubtarefasPendentes_lancaException() {
        Tarefa t = tarefa(StatusTarefa.EM_ANDAMENTO);
        when(tarefaRepository.findById(t.getId())).thenReturn(Optional.of(t));
        when(subtarefaRepository.existsByTarefaIdAndStatusNot(t.getId(), StatusTarefa.CONCLUIDA))
                .thenReturn(true);

        assertThatThrownBy(() -> tarefaService.atualizarStatus(t.getId(), StatusTarefa.CONCLUIDA))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("subtarefas não concluídas");
    }

    @Test
    @DisplayName("atualizarStatus() para CONCLUIDA deve preencher dataConclusao quando todas subtarefas concluídas")
    void atualizarStatus_paraConcluidaSemSubtarefasPendentes_preencheDataConclusao() {
        Tarefa t = tarefa(StatusTarefa.EM_ANDAMENTO);
        when(tarefaRepository.findById(t.getId())).thenReturn(Optional.of(t));
        when(subtarefaRepository.existsByTarefaIdAndStatusNot(t.getId(), StatusTarefa.CONCLUIDA))
                .thenReturn(false);
        when(tarefaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse result = tarefaService.atualizarStatus(t.getId(), StatusTarefa.CONCLUIDA);

        assertThat(result.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(result.getDataConclusao()).isNotNull();
    }

    @Test
    @DisplayName("atualizarStatus() para EM_ANDAMENTO deve limpar dataConclusao")
    void atualizarStatus_paraEmAndamento_limpaDataConclusao() {
        Tarefa t = tarefa(StatusTarefa.CONCLUIDA);
        t.setDataConclusao(LocalDateTime.now());
        when(tarefaRepository.findById(t.getId())).thenReturn(Optional.of(t));
        when(tarefaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TarefaResponse result = tarefaService.atualizarStatus(t.getId(), StatusTarefa.EM_ANDAMENTO);

        assertThat(result.getDataConclusao()).isNull();
    }

    @Test
    @DisplayName("atualizarStatus() deve lançar NotFoundException quando tarefa inexistente")
    void atualizarStatus_tarefaInexistente_lancaException() {
        UUID id = UUID.randomUUID();
        when(tarefaRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarefaService.atualizarStatus(id, StatusTarefa.EM_ANDAMENTO))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("listar() sem filtros deve chamar findAll")
    void listar_semFiltros_chamaFindAll() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Tarefa> page = new PageImpl<>(List.of(tarefa(StatusTarefa.PENDENTE)));
        when(tarefaRepository.findAll(pageable)).thenReturn(page);

        Page<TarefaResponse> result = tarefaService.listar(null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(tarefaRepository).findAll(pageable);
    }

    @Test
    @DisplayName("listar() com usuarioId deve chamar findByUsuarioId")
    void listar_comUsuarioId_chamaFindByUsuarioId() {
        UUID uid = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Tarefa> page = new PageImpl<>(List.of(tarefa(StatusTarefa.PENDENTE)));
        when(tarefaRepository.findByUsuarioId(uid, pageable)).thenReturn(page);

        Page<TarefaResponse> result = tarefaService.listar(null, uid, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(tarefaRepository).findByUsuarioId(uid, pageable);
    }

    @Test
    @DisplayName("listar() com status e usuarioId deve chamar findByStatusAndUsuarioId")
    void listar_comStatusEUsuarioId_chamaFindByStatusAndUsuarioId() {
        UUID uid = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Tarefa> page = new PageImpl<>(List.of(tarefa(StatusTarefa.PENDENTE)));
        when(tarefaRepository.findByStatusAndUsuarioId(StatusTarefa.PENDENTE, uid, pageable)).thenReturn(page);

        Page<TarefaResponse> result = tarefaService.listar(StatusTarefa.PENDENTE, uid, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(tarefaRepository).findByStatusAndUsuarioId(StatusTarefa.PENDENTE, uid, pageable);
    }

    @Test
    @DisplayName("listar() com status deve chamar findByStatus")
    void listar_comStatus_chamaFindByStatus() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Tarefa> page = new PageImpl<>(List.of(tarefa(StatusTarefa.EM_ANDAMENTO)));
        when(tarefaRepository.findByStatus(StatusTarefa.EM_ANDAMENTO, pageable)).thenReturn(page);

        Page<TarefaResponse> result = tarefaService.listar(StatusTarefa.EM_ANDAMENTO, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(tarefaRepository).findByStatus(StatusTarefa.EM_ANDAMENTO, pageable);
    }
}
