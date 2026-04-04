package totvs.desafio.totvs.ipaas.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StatusTarefa – Testes de Domínio")
class StatusTarefaTest {

    @ParameterizedTest(name = "fromValue(\"{0}\") deve retornar o enum correspondente")
    @ValueSource(strings = {"PENDENTE", "pendente", "Pendente",
                            "EM_ANDAMENTO", "em_andamento", "Em_Andamento",
                            "CONCLUIDA", "concluida", "Concluida"})
    void fromValue_valoresValidos_retornaEnum(String input) {
        StatusTarefa result = StatusTarefa.fromValue(input);
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(input.toUpperCase());
    }

    @Test
    @DisplayName("fromValue(null) deve retornar null")
    void fromValue_null_retornaNull() {
        assertThat(StatusTarefa.fromValue(null)).isNull();
    }

    @Test
    @DisplayName("fromValue(valor inválido) deve lançar IllegalArgumentException")
    void fromValue_valorInvalido_lancaException() {
        assertThatThrownBy(() -> StatusTarefa.fromValue("INVALIDO"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Valor de status inválido")
                .hasMessageContaining("INVALIDO");
    }

    @Test
    @DisplayName("fromValue(string vazia) deve lançar IllegalArgumentException")
    void fromValue_stringVazia_lancaException() {
        assertThatThrownBy(() -> StatusTarefa.fromValue(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Valor de status inválido");
    }
}
