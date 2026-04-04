package totvs.desafio.totvs.ipaas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.tags.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OpenApiCustomizer;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OpenApiConfig – Testes de Configuração")
class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    @DisplayName("customOpenAPI() deve retornar OpenAPI com info, tags e externalDocs configurados")
    void customOpenAPI_deveRetornarConfiguracaoCompleta() {
        OpenAPI openAPI = config.customOpenAPI();

        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getInfo()).isNotNull();
        assertThat(openAPI.getInfo().getTitle()).contains("Gerenciamento de Tarefas");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
        assertThat(openAPI.getInfo().getDescription()).isNotBlank();
        assertThat(openAPI.getExternalDocs()).isNotNull();
        assertThat(openAPI.getExternalDocs().getUrl()).contains("github.com");
        assertThat(openAPI.getTags()).hasSize(3);
    }

    @Test
    @DisplayName("tagOrderCustomizer() deve substituir tags do OpenAPI com a ordem definida")
    void tagOrderCustomizer_deveOrdenarTags() {
        OpenApiCustomizer customizer = config.tagOrderCustomizer();
        assertThat(customizer).isNotNull();

        // Cria um OpenAPI com tags em ordem diferente para verificar a substituição
        OpenAPI openAPI = new OpenAPI();
        openAPI.setTags(new ArrayList<>(List.of(
                new Tag().name("Subtarefas"),
                new Tag().name("Tarefas"),
                new Tag().name("Usuarios")
        )));

        customizer.customise(openAPI);

        List<String> tagNames = openAPI.getTags().stream().map(Tag::getName).toList();
        assertThat(tagNames).containsExactly("Usuarios", "Tarefas", "Subtarefas");
    }

    @Test
    @DisplayName("tagOrderCustomizer() deve funcionar mesmo quando tags originais são null")
    void tagOrderCustomizer_semTagsOriginais_deveDefinirTags() {
        OpenApiCustomizer customizer = config.tagOrderCustomizer();
        OpenAPI openAPI = new OpenAPI();

        customizer.customise(openAPI);

        assertThat(openAPI.getTags()).isNotNull();
        assertThat(openAPI.getTags()).hasSize(3);
    }
}
