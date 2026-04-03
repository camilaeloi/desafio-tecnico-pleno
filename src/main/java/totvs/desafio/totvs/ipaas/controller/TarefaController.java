package totvs.desafio.totvs.ipaas.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import totvs.desafio.totvs.ipaas.api.TarefasApi;
import totvs.desafio.totvs.ipaas.domain.StatusTarefa;
import totvs.desafio.totvs.ipaas.dto.StatusUpdateRequest;
import totvs.desafio.totvs.ipaas.dto.TarefaPageResponse;
import totvs.desafio.totvs.ipaas.dto.TarefaRequest;
import totvs.desafio.totvs.ipaas.dto.TarefaResponse;
import totvs.desafio.totvs.ipaas.service.TarefaService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TarefaController implements TarefasApi {

    private final TarefaService tarefaService;

    @Override
    public ResponseEntity<TarefaResponse> criarTarefa(TarefaRequest tarefaRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.criar(tarefaRequest));
    }

    @Override
    public ResponseEntity<TarefaPageResponse> listarTarefas(String status, UUID usuarioId, Integer page, Integer size) {
        StatusTarefa statusEnum = status != null ? StatusTarefa.fromValue(status) : null;

        var pageable = PageRequest.of(page, size, Sort.by("dataCriacao").descending());
        var paged = tarefaService.listar(statusEnum, usuarioId, pageable);

        TarefaPageResponse response = new TarefaPageResponse()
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
    public ResponseEntity<TarefaResponse> atualizarStatusTarefa(UUID id, StatusUpdateRequest statusUpdateRequest) {
        return ResponseEntity.ok(tarefaService.atualizarStatus(id, statusUpdateRequest.getStatus()));
    }
}
