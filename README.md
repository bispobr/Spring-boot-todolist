# TodoList API

API REST desenvolvida com Java 21 e Spring Boot 3 para gerenciamento de tarefas, com operações CRUD, paginação, cache, validação, documentação e monitoramento restrito.

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de tarefas.
- Listagem paginada com ordenação e limite máximo de 100 itens por página.
- Validação dos dados de entrada.
- Respostas de erro interno sem exposição de mensagens técnicas.
- Identificador de correlação por requisição (X-Correlation-ID).
- Cache local para consulta, atualização e remoção.
- Documentação interativa com Swagger/OpenAPI.
- Endpoint de saúde restrito do Spring Boot Actuator.
- Testes automatizados com JUnit 5 e Mockito.
- Execução em container Docker.

## Tecnologias

- Java 21
- Spring Boot 3.4.3
- Maven 3.9.9 (Maven Wrapper)
- Spring Data JPA e H2
- Springdoc/OpenAPI
- Spring Boot Actuator
- JUnit 5 e Mockito
- Docker com Eclipse Temurin 21 JRE

## Requisitos

- JDK 21
- Docker (opcional)

## Executando localmente

Clone o repositório:

```bash
git clone https://github.com/bispobr/Spring-boot-todolist.git
cd Spring-boot-todolist
```

Execute com o perfil padrão:

```bash
./mvnw spring-boot:run
```

A API estará disponível em http://localhost:8080.

O console H2 permanece desabilitado no perfil padrão. Para habilitá-lo explicitamente em desenvolvimento:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Console: http://localhost:8080/h2-console.

## Swagger / OpenAPI

Com a aplicação em execução, acesse http://localhost:8080/swagger-ui/index.html.

## Actuator

Somente o endpoint de saúde é exposto pela configuração padrão:

```text
GET /actuator/health
```

Detalhes internos de saúde não são retornados publicamente.

## API

### Listar tarefas (paginado)

```http
GET /api/tarefas?page=0&size=20&sort=id,asc
```

Parâmetros:
- page: índice da página, iniciado em zero (padrão: 0).
- size: quantidade de itens por página (padrão: 20, máximo: 100).
- sort: propriedade e direção da ordenação (padrão: id,asc).

A resposta segue o formato de página do Spring Data, com content, totalElements, totalPages, number e size.

### Buscar tarefa

```http
GET /api/tarefas/{id}
```

### Criar tarefa

```http
POST /api/tarefas
Content-Type: application/json
```

```json
{
  "titulo": "Estudar Spring Boot",
  "descricao": "Revisar desenvolvimento de APIs REST",
  "completo": false
}
```

### Atualizar tarefa

```http
PUT /api/tarefas/{id}
Content-Type: application/json
```

### Excluir tarefa

```http
DELETE /api/tarefas/{id}
```

## Tratamento de erros e rastreabilidade

Respostas HTTP 500 apresentam mensagem genérica e o campo correlationId. O mesmo identificador é enviado no cabeçalho X-Correlation-ID e registrado nos logs. Clientes podem enviar um identificador próprio com caracteres alfanuméricos, ponto, sublinhado ou hífen (até 64 caracteres); valores inválidos são substituídos por UUID.

## Testes

Execute:

```bash
./mvnw test
```

## Docker

Gere o pacote:

```bash
./mvnw clean package
```

Construa e execute a imagem:

```bash
docker build -t todolist .
docker run -p 8080:8080 todolist
```
