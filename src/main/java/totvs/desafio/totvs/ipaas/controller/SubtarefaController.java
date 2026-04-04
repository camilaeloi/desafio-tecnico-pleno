package totvs.desafio.totvs.ipaas.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import totvs.desafio.totvs.ipaas.api.SubtarefasApi;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.dto.StatusUpdateRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaPageResponse;
import totvs.desafio.totvs.ipaas.dto.SubtarefaRequest;
import totvs.desafio.totvs.ipaas.dto.SubtarefaResponse;
import totvs.desafio.totvs.ipaas.service.SubtarefaService;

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
    public ResponseEntity<SubtarefaPageResponse> listarSubtarefas(UUID tarefaId, String status, Integer page, Integer size) {
        StatusTarefa statusEnum = status != null ? StatusTarefa.fromValue(status) : null;

        var pageable = PageRequest.of(page, size, Sort.by("dataCriacao").descending());
        var paged = subtarefaService.listarPorTarefa(tarefaId, statusEnum, pageable);

        SubtarefaPageResponse response = new SubtarefaPageResponse()
                .content(paged.getContent())
                .page(paged.getNumber())
                .size(paged.getSize())
                .totalElements(paged.getTotalElements())
                .totalPages(paged.getTotalPages())
                .last(paged.isLast());

        if (paged.getContent().isEmpty() && page > 0) {
            int ultimaPagina = paged.getTotalPages() - 1;
            response.setMessage(String.format(
                    "Nenhum dado na página %d. A paginação inicia em 0. "
                    + "Última página com dados: %d (páginas disponíveis: 0 a %d).",
                    page, ultimaPagina, ultimaPagina));
        }

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<SubtarefaResponse> atualizarStatusSubtarefa(UUID id, StatusUpdateRequest statusUpdateRequest) {
        return ResponseEntity.ok(subtarefaService.atualizarStatus(id, statusUpdateRequest.getStatus()));
    }
}
