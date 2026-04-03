package totvs.desafio.totvs.ipaas.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import totvs.desafio.totvs.ipaas.domain.Usuario;
import totvs.desafio.totvs.ipaas.dto.UsuarioRequest;
import totvs.desafio.totvs.ipaas.dto.UsuarioResponse;
import totvs.desafio.totvs.ipaas.exception.RecursoExistenteException;
import totvs.desafio.totvs.ipaas.exception.NotFoundException;
import totvs.desafio.totvs.ipaas.repository.UsuarioRepository;
import totvs.desafio.totvs.ipaas.service.impl.UsuarioServiceImpl;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioService – Testes Unitários")
class UsuarioServiceTest {

    @Mock
    UsuarioRepository usuarioRepository;

    @InjectMocks
    UsuarioServiceImpl usuarioService;

    @Test
    @DisplayName("criar() deve retornar DTO quando email ainda não cadastrado")
    void criar_emailNovo_retornaDTO() {
        var request = new UsuarioRequest("Maria Silva", "maria@email.com");
        var usuario = Usuario.builder()
                .id(UUID.randomUUID()).nome("Maria Silva").email("maria@email.com").build();

        when(usuarioRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        UsuarioResponse result = usuarioService.criar(request);

        assertThat(result.getNome()).isEqualTo("Maria Silva");
        assertThat(result.getEmail()).isEqualTo("maria@email.com");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("criar() deve lançar RecursoExistenteException quando email já existe")
    void criar_emailDuplicado_lancaException() {
        var request = new UsuarioRequest("João", "joao@email.com");
        when(usuarioRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.criar(request))
                .isInstanceOf(RecursoExistenteException.class)
                .hasMessageContaining("joao@email.com");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("buscarPorId() deve retornar DTO quando usuário existe")
    void buscarPorId_existente_retornaDTO() {
        UUID id = UUID.randomUUID();
        var usuario = Usuario.builder().id(id).nome("Ana").email("ana@email.com").build();
        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));

        UsuarioResponse result = usuarioService.buscarPorId(id);

        assertThat(result.getId()).isEqualTo(id);
    }

    @Test
    @DisplayName("buscarPorId() deve lançar NotFoundException quando usuário não existe")
    void buscarPorId_inexistente_lancaException() {
        UUID id = UUID.randomUUID();
        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.buscarPorId(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    @DisplayName("buscarEntidadePorId() deve retornar entidade quando existe")
    void buscarEntidadePorId_existente_retornaEntidade() {
        UUID id = UUID.randomUUID();
        var usuario = Usuario.builder().id(id).nome("Pedro").email("pedro@email.com").build();
        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));

        Usuario result = usuarioService.buscarEntidadePorId(id);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getNome()).isEqualTo("Pedro");
    }

    @Test
    @DisplayName("buscarEntidadePorId() deve lançar NotFoundException quando não existe")
    void buscarEntidadePorId_inexistente_lancaException() {
        UUID id = UUID.randomUUID();
        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.buscarEntidadePorId(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
