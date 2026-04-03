package totvs.desafio.totvs.ipaas.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import totvs.desafio.totvs.ipaas.api.UsuariosApi;
import totvs.desafio.totvs.ipaas.dto.UsuarioRequest;
import totvs.desafio.totvs.ipaas.dto.UsuarioResponse;
import totvs.desafio.totvs.ipaas.service.UsuarioService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class UsuarioController implements UsuariosApi {

    private final UsuarioService usuarioService;

    @Override
    public ResponseEntity<UsuarioResponse> criarUsuario(UsuarioRequest usuarioRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(usuarioRequest));
    }

    @Override
    public ResponseEntity<UsuarioResponse> buscarUsuarioPorId(UUID id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }
}
