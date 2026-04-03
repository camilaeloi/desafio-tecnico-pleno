package totvs.desafio.totvs.ipaas.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import totvs.desafio.totvs.ipaas.dto.UsuarioRequest;
import totvs.desafio.totvs.ipaas.dto.UsuarioResponse;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("UsuarioController – Testes de Integração")
class UsuarioControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("POST /usuarios → 201 Created com corpo correto")
    void criarUsuario_dadosValidos_retorna201() {
        var request = new UsuarioRequest("Carlos", "carlos@email.com");

        ResponseEntity<UsuarioResponse> response = restTemplate.postForEntity(
                "/usuarios", request, UsuarioResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getNome()).isEqualTo("Carlos");
        assertThat(response.getBody().getEmail()).isEqualTo("carlos@email.com");
    }

    @Test
    @DisplayName("POST /usuarios → 400 quando nome ausente")
    void criarUsuario_nomeAusente_retorna400() {
        var request = Map.of("email", "test@test.com");

        ResponseEntity<Map> response = restTemplate.postForEntity("/usuarios", request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().toString()).contains("nome");
    }

    @Test
    @DisplayName("POST /usuarios → 409 quando email já existe")
    void criarUsuario_emailDuplicado_retorna409() {
        var primeiro = new UsuarioRequest("Ana", "ana@email.com");
        restTemplate.postForEntity("/usuarios", primeiro, UsuarioResponse.class);

        var duplicado = new UsuarioRequest("Ana Maria", "ana@email.com");
        ResponseEntity<String> response = restTemplate.postForEntity("/usuarios", duplicado, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("GET /usuarios/{id} → 200 quando usuário existe")
    void buscarUsuario_existente_retorna200() {
        var request = new UsuarioRequest("Mariana", "mari@email.com");
        var criado = restTemplate.postForEntity("/usuarios", request, UsuarioResponse.class);
        var id = criado.getBody().getId();

        ResponseEntity<UsuarioResponse> response = restTemplate.getForEntity("/usuarios/" + id, UsuarioResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getNome()).isEqualTo("Mariana");
    }

    @Test
    @DisplayName("GET /usuarios/{id} → 404 quando usuário não existe")
    void buscarUsuario_inexistente_retorna404() {
        String idInexistente = java.util.UUID.randomUUID().toString();

        ResponseEntity<Void> response = restTemplate.getForEntity("/usuarios/" + idInexistente, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("GET /usuarios/{id} → 400 quando UUID tem formato inválido")
    void buscarUsuario_uuidInvalido_retorna400() {
        ResponseEntity<String> response = restTemplate.getForEntity("/usuarios/nao-e-uuid", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("id");
    }

    @Test
    @DisplayName("POST /usuarios → 400 quando body é JSON malformado")
    void criarUsuario_jsonMalformado_retorna400() {
        var headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        var entity = new org.springframework.http.HttpEntity<>("{invalido", headers);

        ResponseEntity<String> response = restTemplate.postForEntity("/usuarios", entity, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("malformado");
    }
}
