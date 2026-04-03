package totvs.desafio.totvs.ipaas.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import totvs.desafio.totvs.ipaas.dto.ErrorResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("GlobalExceptionHandler – Testes Unitários")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("handleMissingParam() deve retornar 400 com nome do parâmetro ausente")
    void handleMissingParam_retorna400() {
        var ex = new MissingServletRequestParameterException("status", "String");

        ResponseEntity<ErrorResponse> response = handler.handleMissingParam(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).contains("status");
    }

    @Test
    @DisplayName("handleGeneric() deve retornar 500 sem vazar detalhes internos")
    void handleGeneric_retorna500() {
        var ex = new RuntimeException("NullPointerException inesperada");

        ResponseEntity<ErrorResponse> response = handler.handleGeneric(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getMessage()).contains("Erro interno");
        assertThat(response.getBody().getMessage()).doesNotContain("NullPointer");
    }

    @Test
    @DisplayName("handleNotReadable() com message null deve retornar mensagem genérica")
    void handleNotReadable_messageNull_retornaMensagemGenerica() {
        var ex = mock(HttpMessageNotReadableException.class);
        when(ex.getMessage()).thenReturn(null);

        ResponseEntity<ErrorResponse> response = handler.handleNotReadable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).contains("malformado");
    }

    @Test
    @DisplayName("handleNotReadable() com StatusTarefa inválido deve retornar mensagem específica")
    void handleNotReadable_statusTarefaInvalido_retornaMensagemEspecifica() {
        var ex = mock(HttpMessageNotReadableException.class);
        when(ex.getMessage()).thenReturn("Cannot deserialize value of type StatusTarefa");

        ResponseEntity<ErrorResponse> response = handler.handleNotReadable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).contains("PENDENTE, EM_ANDAMENTO ou CONCLUIDA");
    }

    @Test
    @DisplayName("handleTypeMismatch() com requiredType null deve exibir 'desconhecido'")
    void handleTypeMismatch_requiredTypeNull_exibeDesconhecido() {
        var ex = new MethodArgumentTypeMismatchException("abc", null, "id", null, null);

        ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).contains("desconhecido");
    }

    @Test
    @DisplayName("handleTypeMismatch() com requiredType presente deve exibir o tipo")
    void handleTypeMismatch_requiredTypePresente_exibeTipo() {
        var ex = new MethodArgumentTypeMismatchException("abc", java.util.UUID.class, "id", null, null);

        ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).contains("UUID");
    }
}
