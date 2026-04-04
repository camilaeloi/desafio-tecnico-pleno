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
@DisplayName("SubtarefaController – Testes de Integração")
class SubtarefaControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    private UUID tarefaId;

    @BeforeEach
    void setUp() {
        var userResp = restTemplate.postForEntity("/usuarios",
                new UsuarioRequest("Sub", "sub@it.com"), UsuarioResponse.class);
        UUID usuarioId = userResp.getBody().getId();

        var tarefaResp = restTemplate.postForEntity("/tarefas",
                new TarefaRequest("Base", usuarioId), TarefaResponse.class);
        tarefaId = tarefaResp.getBody().getId();
    }

    private UUID criarSubtarefa(String titulo) {
        var request = new SubtarefaRequest(titulo);
        var response = restTemplate.postForEntity("/tarefas/" + tarefaId + "/subtarefas",
                request, SubtarefaResponse.class);
        return response.getBody().getId();
    }

    @Test
    @DisplayName("POST /tarefas/{tarefaId}/subtarefas → 201 Created")
    void criarSubtarefa_dadosValidos_retorna201() {
        var request = new SubtarefaRequest("Sub 1").descricao("Desc");
        var response = restTemplate.postForEntity("/tarefas/" + tarefaId + "/subtarefas",
                request, SubtarefaResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(response.getBody().getTarefaId()).isEqualTo(tarefaId);
    }

    @Test
    @DisplayName("GET /tarefas/{tarefaId}/subtarefas → 200 com paginação")
    void listarSubtarefas_retorna200Paginado() {
        criarSubtarefa("Sub A");
        criarSubtarefa("Sub B");

        var response = restTemplate.getForEntity(
                "/tarefas/" + tarefaId + "/subtarefas",
                SubtarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).hasSize(2);
        assertThat(response.getBody().getTotalElements()).isEqualTo(2);
        assertThat(response.getBody().getPage()).isEqualTo(0);
    }

    @Test
    @DisplayName("GET /tarefas/{tarefaId}/subtarefas?status=PENDENTE → 200 filtrado")
    void listarSubtarefas_porStatus_retorna200() {
        criarSubtarefa("Sub Pendente");
        UUID subId = criarSubtarefa("Sub Concluida");
        restTemplate.exchange("/subtarefas/" + subId + "/status",
                HttpMethod.PATCH, new HttpEntity<>(new StatusUpdateRequest(StatusTarefa.CONCLUIDA)),
                SubtarefaResponse.class);

        var response = restTemplate.getForEntity(
                "/tarefas/" + tarefaId + "/subtarefas?status=PENDENTE",
                SubtarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).hasSize(1);
        assertThat(response.getBody().getContent().get(0).getStatus()).isEqualTo(StatusTarefa.PENDENTE);
    }


    @Test
    @DisplayName("PATCH /subtarefas/{id}/status → 200 ao concluir subtarefa")
    void atualizarStatusSubtarefa_paraConcluida_retorna200ComDataConclusao() {
        UUID subId = criarSubtarefa("Sub concluir");
        var update = new StatusUpdateRequest(StatusTarefa.CONCLUIDA);

        var response = restTemplate.exchange(
                "/subtarefas/" + subId + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(update),
                SubtarefaResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(response.getBody().getDataConclusao()).isNotNull();
    }

    @Test
    @DisplayName("Subtarefa CONCLUIDA deve liberar conclusão da tarefa pai")
    void atualizarStatusSubtarefa_todasConcluidas_permiteConcluirTarefa() {
        UUID subId = criarSubtarefa("Sub única");

        var subResp = restTemplate.exchange(
                "/subtarefas/" + subId + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(new StatusUpdateRequest(StatusTarefa.CONCLUIDA)),
                SubtarefaResponse.class);
        assertThat(subResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        var tarefaResp = restTemplate.exchange(
                "/tarefas/" + tarefaId + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(new StatusUpdateRequest(StatusTarefa.CONCLUIDA)),
                TarefaResponse.class);

        assertThat(tarefaResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tarefaResp.getBody().getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(tarefaResp.getBody().getDataConclusao()).isNotNull();
    }

    @Test
    @DisplayName("POST /tarefas/{tarefaId}/subtarefas → 404 quando tarefa inexistente")
    void criarSubtarefa_tarefaInexistente_retorna404() {
        var response = restTemplate.postForEntity(
                "/tarefas/" + UUID.randomUUID() + "/subtarefas",
                new SubtarefaRequest("Sub"),
                String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("POST /tarefas/{tarefaId}/subtarefas → 400 quando titulo ausente")
    void criarSubtarefa_tituloAusente_retorna400() {
        var payloadInvalido = Map.of("descricao", "desc");

        var response = restTemplate.postForEntity(
                "/tarefas/" + tarefaId + "/subtarefas",
                payloadInvalido,
                Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().toString()).contains("titulo");
    }

    @Test
    @DisplayName("GET /tarefas/{tarefaId}/subtarefas?page=99 → 200 com message de paginação quando página vazia")
    void listarSubtarefas_paginaForaDoRange_retorna200ComMensagem() {
        criarSubtarefa("Sub Paginação");

        var response = restTemplate.exchange(
                "/tarefas/" + tarefaId + "/subtarefas?page=99&size=10",
                HttpMethod.GET,
                null,
                SubtarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isEmpty();
        assertThat(response.getBody().getMessage()).isNotNull();
        assertThat(response.getBody().getMessage()).contains("Nenhum dado na página");
    }

    @Test
    @DisplayName("GET /tarefas/{tarefaId}/subtarefas → 200 sem filtro de status (status=null)")
    void listarSubtarefas_semFiltroStatus_retorna200() {
        criarSubtarefa("Sub Sem Filtro A");
        criarSubtarefa("Sub Sem Filtro B");

        var response = restTemplate.getForEntity(
                "/tarefas/" + tarefaId + "/subtarefas",
                SubtarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).hasSize(2);
    }

    @Test
    @DisplayName("GET /tarefas/{tarefaId}/subtarefas?status=CONCLUIDA → 200 página 0 vazia sem message")
    void listarSubtarefas_pagina0Vazia_retorna200SemMensagem() {
        criarSubtarefa("Sub Pendente");

        var response = restTemplate.exchange(
                "/tarefas/" + tarefaId + "/subtarefas?status=CONCLUIDA&page=0&size=10",
                HttpMethod.GET,
                null,
                SubtarefaPageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).isEmpty();
        assertThat(response.getBody().getMessage()).isNull();
    }
}
