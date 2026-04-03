package totvs.desafio.totvs.ipaas.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final List<Tag> ORDERED_TAGS = List.of(
            new Tag().name("Usuarios").description("Gerenciamento de usuários"),
            new Tag().name("Tarefas").description("Gerenciamento de tarefas"),
            new Tag().name("Subtarefas").description("Gerenciamento de subtarefas")
    );

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Gerenciamento de Tarefas – Desafio iPaaS")
                        .version("1.0.0")
                        .description("""
                                API RESTful para gerenciamento de tarefas internas, desenvolvida como \
                                desafio técnico para a vaga de Desenvolvedor(a) Backend Java Pleno na iPaaS TOTVS.

                                ### Funcionalidades
                                - Cadastro de usuários com email único
                                - CRUD de tarefas vinculadas a usuários
                                - Subtarefas vinculadas a tarefas
                                - Paginação e filtros combinados (status + usuarioId)
                                - Controle de status: `PENDENTE` → `EM_ANDAMENTO` → `CONCLUIDA`

                                ### Regras de negócio
                                - **Email único:** tentativa de cadastro com email duplicado retorna `409 Conflict`
                                - **Conclusão bloqueada:** uma tarefa só pode ser concluída se **todas** as subtarefas \
                                estiverem `CONCLUIDA` (caso contrário, `422 Unprocessable Entity`)
                                - **dataConclusao automática:** preenchida ao concluir e limpa ao reabrir
                                - **Independência de subtarefa:** alterar o status de uma subtarefa não altera \
                                automaticamente o status da tarefa pai
                                """))
                .externalDocs(new ExternalDocumentation()
                        .description("Código-fonte e README do projeto")
                        .url("https://github.com/camilaeloi/desafio-tecnico-pleno"))
                .tags(ORDERED_TAGS);
    }

    @Bean
    public OpenApiCustomizer tagOrderCustomizer() {
        return openApi -> openApi.setTags(ORDERED_TAGS);
    }
}
