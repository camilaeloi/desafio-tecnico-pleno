package totvs.desafio.totvs.ipaas.service;

import totvs.desafio.totvs.ipaas.domain.Usuario;
import totvs.desafio.totvs.ipaas.dto.UsuarioRequest;
import totvs.desafio.totvs.ipaas.dto.UsuarioResponse;

import java.util.UUID;

public interface UsuarioService {

    UsuarioResponse criar(UsuarioRequest request);

    UsuarioResponse buscarPorId(UUID id);

    Usuario buscarEntidadePorId(UUID id);
}
