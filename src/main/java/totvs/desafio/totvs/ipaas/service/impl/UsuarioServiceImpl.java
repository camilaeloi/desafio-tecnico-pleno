package totvs.desafio.totvs.ipaas.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import totvs.desafio.totvs.ipaas.domain.Usuario;
import totvs.desafio.totvs.ipaas.dto.UsuarioRequest;
import totvs.desafio.totvs.ipaas.dto.UsuarioResponse;
import totvs.desafio.totvs.ipaas.exception.RecursoExistenteException;
import totvs.desafio.totvs.ipaas.exception.NotFoundException;
import totvs.desafio.totvs.ipaas.repository.UsuarioRepository;
import totvs.desafio.totvs.ipaas.service.UsuarioService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RecursoExistenteException("E-mail já cadastrado: " + request.getEmail());
        }
        Usuario usuario = Usuario.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .build();
        Usuario salvo = usuarioRepository.save(usuario);
        return new UsuarioResponse()
                .id(salvo.getId())
                .nome(salvo.getNome())
                .email(salvo.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(UUID id) {
        return usuarioRepository.findById(id)
                .map(u -> new UsuarioResponse()
                        .id(u.getId())
                        .nome(u.getNome())
                        .email(u.getEmail()))
                .orElseThrow(() -> NotFoundException.usuario(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorId(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> NotFoundException.usuario(id));
    }
}
