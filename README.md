# 📋 API de Gerenciamento de Tarefas – Desafio iPaaS TOTVS

API RESTful para gerenciamento de tarefas internas, desenvolvida como desafio técnico para a vaga de **Desenvolvedor(a) Backend Java Pleno** na iPaaS TOTVS.

A API permite que usuários criem, atualizem e acompanhem suas tarefas e subtarefas, com regras de negócio bem definidas, validações, paginação, filtros combinados e documentação interativa via Swagger.

---

## 🏗️ Arquitetura e Decisões de Design

Antes de entrar no código, vale dar uma visão geral de como o projeto foi organizado e o motivo dessas escolhas:

- **API-First como ponto de partida** — O desenvolvimento começa pelo arquivo `openapi.yaml`, que define os endpoints, contratos de entrada/saída e regras da API. A partir dele, são gerados automaticamente os DTOs e as interfaces dos controllers. Com isso, documentação e implementação caminham juntas — qualquer mudança no contrato já se reflete no código.

- **Separação clara de responsabilidades** — A estrutura segue uma divisão bem definida: controllers lidam com as requisições HTTP, services concentram a lógica de negócio e repositories fazem o acesso ao banco. Isso ajuda a manter o código organizado, facilita testes e reduz acoplamento.

- **Services com interface e implementação** — Os serviços são definidos por interfaces e implementados separadamente. Na prática, isso dá mais flexibilidade, principalmente para testes e possíveis evoluções, sem impactar quem consome esses serviços.

- **Tratamento centralizado de exceções** — O tratamento de erros fica concentrado em um único ponto (`GlobalExceptionHandler`), responsável por capturar exceções e devolver respostas padronizadas, com mensagens consistentes e códigos HTTP apropriados.

- **Banco em memória para desenvolvimento** — Para simplificar a execução local, foi utilizado o H2 em memória. Assim, não é necessário configurar banco externo, e a aplicação já sobe com dados iniciais para facilitar testes e validações.

---

## 🚀 Tecnologias Utilizadas

| Tecnologia | Versão | Descrição |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.4.2 | Framework principal |
| Spring Data JPA | — | Persistência com repositórios |
| H2 Database | — | Banco relacional em memória |
| Spring Validation | — | Bean Validation (Jakarta) |
| Spring Actuator | — | Health check e monitoramento |
| springdoc-openapi | 2.8.6 | OpenAPI 3 + Swagger UI |
| OpenAPI Generator | 7.12.0 | Geração de DTOs e interfaces de API a partir do contrato |
| Lombok | — | Redução de códigos repetitivos |
| JUnit 5 + Mockito | — | Testes unitários |
| TestRestTemplate | — | Testes de integração |
| JaCoCo | 0.8.12 | Cobertura de testes |
| Docker + Compose | — | Containerização |

---

## ▶️ Como Rodar

### Sem Docker (Maven)

**Pré-requisitos:** Java 21+, Maven 3.9+

```bash
# Clonar e entrar no projeto
git clone https://github.com/camilaeloi/desafio-tecnico-pleno.git
cd desafio-tecnico-pleno

# Rodar a aplicação
./mvnw spring-boot:run

# A API estará disponível em http://localhost:8080
```

> **Carga inicial:** Ao subir a aplicação, o arquivo `data.sql` insere automaticamente **3 usuários, 15 tarefas** (em todos os status) **e 17 subtarefas**, permitindo testar paginação, filtros e regras de negócio diretamente pelo Swagger sem precisar criar dados manualmente. Nem toda tarefa possui subtarefas — apenas 7 das 15 tarefas têm subtarefas vinculadas, simulando um cenário real.

### Com Docker

**Pré-requisitos:** Docker e Docker Compose instalados

```bash
# Build e execução
docker compose up --build

# Em background
docker compose up --build -d

# Parar
docker compose down
```

### Executar Testes

```bash
# Todos os testes (unitários + integração)
./mvnw clean verify

# Apenas testes unitários
./mvnw test -Dtest="*ServiceTest"

# Apenas testes de integração
./mvnw test -Dtest="*IT"
```

### Relatório de Cobertura (JaCoCo)

```bash
# Gerar relatório após rodar os testes
./mvnw clean test jacoco:report

# Abrir o relatório HTML
# target/site/jacoco/index.html
```

---

## 📚 Documentação da API (Swagger)

Após iniciar a aplicação (`./mvnw spring-boot:run` ou `docker compose up --build`), acesse:

👉 **http://localhost:8080/swagger-ui.html**

A interface do Swagger UI permite visualizar todos os endpoints, parâmetros, schemas de request/response e testar as chamadas diretamente pelo navegador (botão **Try it out**).

| Recurso | URL |
|---|---|
| **Swagger UI** | http://localhost:8080/swagger-ui.html |
| **OpenAPI JSON** | http://localhost:8080/v3/api-docs |
| **OpenAPI YAML** | http://localhost:8080/v3/api-docs.yaml |
| **H2 Console** | http://localhost:8080/h2-console |
| **Health Check** | http://localhost:8080/actuator/health |

> **H2 Console:** JDBC URL `jdbc:h2:mem:tarefasdb`, User `sa`, Password vazio.

---

## 🧪 Testes via Postman

O projeto inclui uma collection do Postman pronta para uso:

📄 **`Postman_Collection_Testes_QA_iPaaS.json`** (na raiz do projeto)

Para importar:
1. Abra o **Postman**
2. Clique em **Import**
3. Selecione o arquivo `Postman_Collection_Testes_QA_iPaaS.json`
4. Certifique-se de que a aplicação está rodando em `http://localhost:8080`
5. Execute as requisições para validar os endpoints

---

## 📡 Endpoints Disponíveis

### 👤 Usuários

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `POST` | `/usuarios` | Criar usuário | 201 / 400 / 409 |
| `GET` | `/usuarios/{id}` | Buscar usuário por ID | 200 / 404 |

### ✅ Tarefas

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `POST` | `/tarefas` | Criar tarefa para um usuário | 201 / 400 / 404 |
| `GET` | `/tarefas` | Listar tarefas com paginação | 200 |
| `GET` | `/tarefas?status=PENDENTE` | Filtrar por status | 200 |
| `GET` | `/tarefas?status=PENDENTE&usuarioId={id}` | Filtros combinados | 200 |
| `GET` | `/tarefas?page=0&size=10` | Com paginação | 200 |
| `PATCH` | `/tarefas/{id}/status` | Atualizar status da tarefa | 200 / 400 / 404 / 422 |

### 📌 Subtarefas

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| `POST` | `/tarefas/{tarefaId}/subtarefas` | Criar subtarefa | 201 / 400 / 404 |
| `GET` | `/tarefas/{tarefaId}/subtarefas` | Listar subtarefas com paginação | 200 / 404 |
| `GET` | `/tarefas/{tarefaId}/subtarefas?status=PENDENTE` | Filtrar por status | 200 / 404 |
| `PATCH` | `/subtarefas/{id}/status` | Atualizar status da subtarefa | 200 / 400 / 404 |

---

## 🧠 Entidades e Regras de Negócio

### 👤 Usuário

| Campo | Tipo | Regra |
|---|---|---|
| `id` | UUID | Gerado automaticamente |
| `nome` | String | Obrigatório |
| `email` | String | Obrigatório, único, formato válido |

### ✅ Tarefa

| Campo | Tipo | Regra |
|---|---|---|
| `id` | UUID | Gerado automaticamente |
| `titulo` | String | Obrigatório |
| `descricao` | String | Opcional |
| `status` | Enum | `PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA` |
| `dataCriacao` | LocalDateTime | Gerada automaticamente |
| `dataConclusao` | LocalDateTime | Preenchida somente quando `CONCLUIDA` |
| `usuarioId` | UUID | Referência ao dono da tarefa |

**Regras:**
- O campo `dataConclusao` só é preenchido quando o status for `CONCLUIDA`; é limpo ao reabrir
- Uma tarefa **só pode ser concluída** se **todas** as suas subtarefas estiverem `CONCLUIDA` (HTTP 422 caso contrário)

### 📌 Subtarefa

| Campo | Tipo | Regra |
|---|---|---|
| `id` | UUID | Gerado automaticamente |
| `titulo` | String | Obrigatório |
| `descricao` | String | Opcional |
| `status` | Enum | `PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA` |
| `dataCriacao` | LocalDateTime | Gerada automaticamente |
| `dataConclusao` | LocalDateTime | Preenchida somente quando `CONCLUIDA` |
| `tarefaId` | UUID | Referência à tarefa principal |

**Regras:**
- Alterar o status da subtarefa **não** altera automaticamente o status da tarefa pai
- Subtarefas pendentes **impedem** a conclusão da tarefa pai

---

## 🛡️ Tratamento de Erros

Todas as respostas de erro seguem um formato padronizado (campos `null` são omitidos do JSON):

**Erro de validação (com detalhes por campo):**
```json
{
  "timestamp": "2026-04-02T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": [
    { "field": "email", "message": "deve ser um endereço de e-mail válido" }
  ]
}
```

**Erro genérico (sem lista de campos):**
```json
{
  "timestamp": "2026-04-02T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Usuário não encontrado com id: 3fa85f64-..."
}
```

| HTTP | Causa |
|---|---|
| 400 | Campo inválido, JSON malformado, enum desconhecido, UUID inválido |
| 404 | Entidade não encontrada |
| 409 | Email já cadastrado (conflito) |
| 422 | Tarefa não pode ser concluída (subtarefas pendentes) |
| 500 | Erro interno inesperado |

---

## 🔐 Validações e Segurança

- **Bean Validation (Jakarta):** `@NotBlank`, `@Email`, `@Size` nos campos obrigatórios
- **GlobalExceptionHandler:** Tratamento centralizado de exceções com respostas padronizadas
- **Enum validation:** Status inválido retorna 400 com mensagem descritiva
- **UUID validation:** Parâmetros de path/query com formato inválido retornam 400
- **Proteção contra stack trace:** Erros 500 não expõem detalhes internos ao cliente

---

## 📁 Estrutura do Projeto

```
src/main/java/totvs/desafio/totvs/ipaas/
├── controller/          # Controllers REST (implementam interfaces geradas)
│   ├── UsuarioController
│   ├── TarefaController
│   └── SubtarefaController
├── service/             # Interfaces de serviço (contrato)
│   ├── UsuarioService
│   ├── TarefaService
│   └── SubtarefaService
├── service/impl/        # Implementações dos serviços
│   ├── UsuarioServiceImpl
│   ├── TarefaServiceImpl
│   └── SubtarefaServiceImpl
├── domain/              # Entidades JPA
│   ├── Usuario
│   ├── Tarefa
│   ├── Subtarefa
│   └── StatusTarefa (enum)
├── repository/          # Repositórios Spring Data JPA
│   ├── UsuarioRepository
│   ├── TarefaRepository
│   └── SubtarefaRepository
├── exception/           # Exceções e handler global
│   ├── GlobalExceptionHandler
│   ├── NotFoundException
│   ├── BusinessException
│   └── RecursoExistenteException
└── config/              # Configurações (OpenAPI)

src/main/resources/
├── application.yaml
└── openapi/
    └── openapi.yaml     # Contrato OpenAPI (source of truth)

target/generated-sources/openapi/  (gerado automaticamente)
├── api/                 # Interfaces de API (UsuariosApi, TarefasApi, SubtarefasApi)
└── dto/                 # DTOs de request/response

src/test/java/
├── service/             # Testes unitários (Mockito)
│   ├── UsuarioServiceTest
│   ├── TarefaServiceTest
│   └── SubtarefaServiceTest
└── controller/          # Testes de integração (TestRestTemplate)
    ├── UsuarioControllerIT
    ├── TarefaControllerIT
    └── SubtarefaControllerIT
```

---

## 🧪 Testes

| Tipo | Classe | Cobertura |
|---|---|---|
| Unitário | `UsuarioServiceTest` | CRUD, email duplicado, not found |
| Unitário | `TarefaServiceTest` | CRUD, regra de conclusão, subtarefas pendentes |
| Unitário | `SubtarefaServiceTest` | CRUD, dataConclusao, not found |
| Integração | `UsuarioControllerIT` | POST 201/400/409, GET 200/404 |
| Integração | `TarefaControllerIT` | POST 201, GET paginado, PATCH status, 422 |
| Integração | `SubtarefaControllerIT` | POST 201/400/404, GET lista, PATCH status, fluxo completo |

**Total: 34 testes**

---

## ✅ Checklist de Requisitos

| Requisito | Status |
|---|---|
| Java 17+ com Spring Boot | ✅ Java 21 + Spring Boot 3.4.2 |
| Regras de negócio isoladas | ✅ Services com interface/impl |
| Projeto organizado por responsabilidades | ✅ controller / service / domain / repository / exception |
| Banco de dados relacional ou em memória | ✅ H2 (relacional in-memory) |
| Validações com Bean Validation | ✅ Jakarta Validation |
| Testes automatizados | ✅ 34 testes (unitários + integração) |
| Docker | ✅ Dockerfile + docker-compose.yml |
| Documentação Swagger/OpenAPI | ✅ openapi.yaml + Swagger UI |
| Paginação e filtros combinados | ✅ `GET /tarefas?status=...&usuarioId=...&page=0&size=10` |
| Testes de exceções e integração | ✅ 400, 404, 409, 422 testados |
| Segurança básica (validações, tratamento de entrada) | ✅ GlobalExceptionHandler + Bean Validation |
