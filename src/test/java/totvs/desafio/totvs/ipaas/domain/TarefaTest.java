package totvs.desafio.totvs.ipaas.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Tarefa – Testes de Domínio")
class TarefaTest {

    @Test
    @DisplayName("prePersist() deve definir status PENDENTE quando status é null")
    void prePersist_statusNull_defineComoPendente() {
        Tarefa tarefa = new Tarefa();
        tarefa.setTitulo("Teste");

        tarefa.prePersist();

        assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(tarefa.getDataCriacao()).isNotNull();
    }

    @Test
    @DisplayName("prePersist() deve manter status existente quando não é null")
    void prePersist_statusJaDefinido_mantem() {
        Tarefa tarefa = new Tarefa();
        tarefa.setTitulo("Teste");
        tarefa.setStatus(StatusTarefa.EM_ANDAMENTO);

        tarefa.prePersist();

        assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.EM_ANDAMENTO);
    }
}
