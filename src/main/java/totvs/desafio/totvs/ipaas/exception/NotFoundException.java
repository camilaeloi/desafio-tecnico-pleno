package totvs.desafio.totvs.ipaas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException usuario(Object id) {
        return new NotFoundException("Usuário não encontrado com id: " + id);
    }

    public static NotFoundException tarefa(Object id) {
        return new NotFoundException("Tarefa não encontrada com id: " + id);
    }

    public static NotFoundException subtarefa(Object id) {
        return new NotFoundException("Subtarefa não encontrada com id: " + id);
    }
}
