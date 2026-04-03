package totvs.desafio.totvs.ipaas.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import totvs.desafio.totvs.ipaas.api.SubtarefasApi;
import totvs.desafio.totvs.ipaas.dto.StatusUpdateRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaResponse;
import totvs.desafio.totvs.ipaas.service.SubtarefaService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class SubtarefaController implements SubtarefasApi {

    private final SubtarefaService subtarefaService;

    @Override
    public ResponseEntity<SubtarefaResponse> criarSubtarefa(UUID tarefaId, SubtarefaRequest subtarefaRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subtarefaService.criar(tarefaId, subtarefaRequest));
    }

    @Override
    public ResponseEntity<List<SubtarefaResponse>> listarSubtarefas(UUID tarefaId) {
        return ResponseEntity.ok(subtarefaService.listarPorTarefa(tarefaId));
    }

    @Override
    public ResponseEntity<SubtarefaResponse> atualizarStatusSubtarefa(UUID id, StatusUpdateRequest statusUpdateRequest) {
        return ResponseEntity.ok(subtarefaService.atualizarStatus(id, statusUpdateRequest.getStatus()));
    }
}
