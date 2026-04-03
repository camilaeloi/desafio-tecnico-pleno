package totvs.desafio.totvs.ipaas.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum StatusTarefa {
    PENDENTE,
    EM_ANDAMENTO,
    CONCLUIDA;

    @JsonCreator
    public static StatusTarefa fromValue(String value) {
        if (value == null) {
            return null;
        }
        try {
            return StatusTarefa.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Valor de status inválido: '" + value + "'. Use: PENDENTE, EM_ANDAMENTO ou CONCLUIDA");
        }
    }
}
