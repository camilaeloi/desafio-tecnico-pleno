package totvs.desafio.totvs.ipaas.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.DirtiesContext;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.dto.*;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("TarefaController – Testes de Integração")
class TarefaControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    private UUID usuarioId;

    @BeforeEach
    void setUp() {
        var request = new UsuarioRequest("IT", "it@it.com");
        var response = restTemplate.postForEntity("/usuarios", request, UsuarioResponse.class);
        usuarioId = response.getBody().getId();
    }

    private UUID criarTarefa(String titulo) {
        var request = new TarefaRequest(titulo, usuarioId);
        var response = restTemplate.postForEntity("/tarefas", request, TarefaResponse.class);
        return response.getBody().getId();
    }

    @Test
    @DisplayName("POST /tarefas → 201 Created")
    void criarTarefa_dadosValidos_retorna201() {
        var request = new TarefaRequest("Tarefa", usuarioId).descricao("Desc");
        var response = restTemplate.postForEntity("/tarefas", request, TarefaResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getStatus()).isEqualTo(StatusTarefa.PENDENTE);
    }

    @Test
    @DisplayName("GET /tarefas?status=PENDENTE&usuarioId={id} → 200 com paginação")
    void listarTarefas_porStatus_retorna200() {
        criarTarefa("Tarefa A");
        criarTarefa("Tarefa B");

        var response = restTemplate.exchange(
                "/tarefas?status=PENDENTE&usuarioId=" + usuarioId,
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("PATCH /tarefas/{id}/status → 200 ao atualizar")
    void atualizarStatus_paraEmAndamento_retorna200() {
        UUID id = criarTarefa("Status Test");
        var update = new StatusUpdateRequest(StatusTarefa.EM_ANDAMENTO);

        var response = restTemplate.exchange(
                "/tarefas/" + id + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(update),
                TarefaResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getStatus()).isEqualTo(StatusTarefa.EM_ANDAMENTO);
    }

    @Test
    @DisplayName("PATCH /tarefas/{id}/status → 422 ao concluir com subtarefas pendentes")
    void atualizarStatus_comSubtarefaPendente_retorna422() {
        UUID tarefaId = criarTarefa("Com Sub");
        restTemplate.postForEntity("/tarefas/" + tarefaId + "/subtarefas",
                new SubtarefaRequest("Sub pendente"), String.class);

        var response = restTemplate.exchange(
                "/tarefas/" + tarefaId + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(new StatusUpdateRequest(StatusTarefa.CONCLUIDA)),
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("PATCH /tarefas/{id}/status → 400 quando status inválido")
    void atualizarStatus_statusInvalido_retorna400() {
        UUID id = criarTarefa("T");
        var payloadInvalido = Map.of("status", "INVALIDO");

        var response = restTemplate.exchange(
                "/tarefas/" + id + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(payloadInvalido),
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("GET /tarefas → 200 sem filtros (paginação padrão)")
    void listarTarefas_semFiltros_retorna200() {
        criarTarefa("Tarefa Sem Filtro");

        var response = restTemplate.exchange(
                "/tarefas",
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isNotEmpty();
    }

    @Test
    @DisplayName("GET /tarefas?status=PENDENTE&usuarioId={id} → 200 filtros combinados")
    void listarTarefas_filtrosCombinados_retorna200() {
        criarTarefa("Tarefa Combo");

        var response = restTemplate.exchange(
                "/tarefas?status=PENDENTE&usuarioId=" + usuarioId,
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).hasSize(1);
    }

    @Test
    @DisplayName("GET /tarefas?page=99 → 200 com message de paginação quando página vazia")
    void listarTarefas_paginaForaDoRange_retorna200ComMensagem() {
        criarTarefa("Tarefa Paginação");

        var response = restTemplate.exchange(
                "/tarefas?page=99&size=10",
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isEmpty();
        assertThat(response.getBody().getMessage()).isNotNull();
        assertThat(response.getBody().getMessage()).contains("Nenhum dado na página");
    }

    @Test
    @DisplayName("GET /tarefas?usuarioId={id} → 200 filtro apenas por usuarioId")
    void listarTarefas_apenasUsuarioId_retorna200() {
        criarTarefa("Tarefa Filtro Usuario");

        var response = restTemplate.exchange(
                "/tarefas?usuarioId=" + usuarioId,
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isNotEmpty();
    }

    @Test
    @DisplayName("GET /tarefas?status=PENDENTE → 200 filtro apenas por status")
    void listarTarefas_apenasStatus_retorna200() {
        criarTarefa("Tarefa Filtro Status");

        var response = restTemplate.exchange(
                "/tarefas?status=PENDENTE",
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isNotEmpty();
    }

    @Test
    @DisplayName("GET /tarefas?status=CONCLUIDA → 200 página 0 vazia sem message")
    void listarTarefas_pagina0Vazia_retorna200SemMensagem() {
        criarTarefa("Tarefa Pendente");

        var response = restTemplate.exchange(
                "/tarefas?status=CONCLUIDA&usuarioId=" + usuarioId + "&page=0&size=10",
                HttpMethod.GET,
                null,
                TarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isEmpty();
        assertThat(response.getBody().getMessage()).isNull();
    }
}
