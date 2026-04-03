package totvs.desafio.totvs.ipaas.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Subtarefa – Testes de Domínio")
class SubtarefaTest {

    @Test
    @DisplayName("prePersist() deve definir status PENDENTE quando status é null")
    void prePersist_statusNull_defineComoPendente() {
        Subtarefa subtarefa = new Subtarefa();
        subtarefa.setTitulo("Teste");

        subtarefa.prePersist();

        assertThat(subtarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(subtarefa.getDataCriacao()).isNotNull();
    }

    @Test
    @DisplayName("prePersist() deve manter status existente quando não é null")
    void prePersist_statusJaDefinido_mantem() {
        Subtarefa subtarefa = new Subtarefa();
        subtarefa.setTitulo("Teste");
        subtarefa.setStatus(StatusTarefa.EM_ANDAMENTO);

        subtarefa.prePersist();

        assertThat(subtarefa.getStatus()).isEqualTo(StatusTarefa.EM_ANDAMENTO);
    }
}
