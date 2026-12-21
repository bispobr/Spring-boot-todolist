# TodoList API

![Java 21](https://img.shields.io/badge/Java-21-blue)
![Spring Boot 3.4.3](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen)
![Maven Wrapper](https://img.shields.io/badge/Maven-Wrapper-C71A36)
![Docker](https://img.shields.io/badge/Docker-supported-2496ED)
![OpenAPI](https://img.shields.io/badge/API-OpenAPI%203-6BA539)

API REST para gerenciamento de tarefas, desenvolvida com Java 21 e Spring Boot 3.4.3. O projeto demonstra operações CRUD, paginação, validação de entradas, cache local, documentação OpenAPI e monitoramento de saúde.

> **Escopo:** aplicação de demonstração. O banco H2 é executado em memória; os registros são perdidos quando a aplicação é encerrada. O projeto não implementa autenticação ou autorização de usuários.

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de tarefas.
- Listagem paginada com ordenação por campos permitidos.
- Validação dos dados recebidos pela API.
- Tratamento centralizado de exceções.
- Identificador de correlação por requisição usando `X-Correlation-ID`.
- Cache local para consulta, atualização e remoção de tarefas.
- Documentação interativa com Swagger UI e OpenAPI.
- Endpoint de saúde do Spring Boot Actuator.
- Testes automatizados com JUnit 5 e Mockito.
- Empacotamento e execução em container Docker.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem e plataforma |
| Spring Boot 3.4.3 | Framework principal |
| Spring Web | API REST |
| Spring Data JPA | Persistência e acesso a dados |
| H2 | Banco de dados em memória |
| Spring Validation | Validação dos dados de entrada |
| Spring Boot Actuator | Endpoint de saúde |
| Springdoc OpenAPI 2.7.0 | Especificação OpenAPI e Swagger UI |
| Maven Wrapper 3.9.9 | Gerenciamento do build |
| JUnit 5 e Mockito | Testes automatizados |
| Docker / Eclipse Temurin 21 JRE | Empacotamento e execução em container |

## Arquitetura e organização

A aplicação segue uma organização em camadas:

- **Controller:** recebe as requisições HTTP, aplica parâmetros de paginação e encaminha as operações.
- **Service:** concentra o fluxo das operações de tarefas e a interação com o repositório.
- **Repository:** utiliza Spring Data JPA para acessar os dados.
- **DTOs:** definem os contratos de entrada e saída da API.
- **Mapper:** converte os objetos de domínio e os DTOs.
- **Exception:** reúne o tratamento de exceções e o filtro responsável pelo identificador de correlação.

O fluxo principal de uma operação HTTP é: Controller → Service → Repository. Os DTOs e o Mapper controlam a representação dos dados expostos pela API.

## Pré-requisitos

- JDK 21.
- Git.
- Docker, somente se desejar executar a aplicação em container.

O Maven não precisa ser instalado separadamente: o projeto disponibiliza o Maven Wrapper.

## Execução local

Clone o repositório e acesse o diretório:

```bash
git clone https://github.com/bispobr/Spring-boot-todolist.git
cd Spring-boot-todolist
```

Inicie a aplicação com o perfil padrão:

```bash
./mvnw spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080
```

No Windows, utilize `mvnw.cmd` no lugar de `./mvnw`.

### Perfis e banco de dados

A configuração padrão utiliza o banco H2 em memória, com URL JDBC `jdbc:h2:mem:todolist`. Portanto, os dados não sobrevivem ao encerramento da aplicação.

O console H2 fica desabilitado no perfil padrão. Para habilitá-lo no ambiente local de desenvolvimento, inicie a aplicação com o perfil `dev`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Console H2:

```text
http://localhost:8080/h2-console
```

O perfil `dev` habilita o console H2 e a exibição de instruções SQL. Não utilize essa configuração como referência de exposição para ambientes públicos.

## API REST

Todos os endpoints de tarefas utilizam o prefixo `/api/tarefas`.

| Método | Endpoint | Descrição | Respostas principais |
|---|---|---|---|
| GET | `/api/tarefas` | Lista tarefas com paginação | 200 |
| GET | `/api/tarefas/{id}` | Consulta uma tarefa | 200, 404 |
| POST | `/api/tarefas` | Cadastra uma tarefa | 201, 400 |
| PUT | `/api/tarefas/{id}` | Atualiza uma tarefa | 200, 400, 404 |
| DELETE | `/api/tarefas/{id}` | Remove uma tarefa | 204, 404 |

### Estrutura de uma tarefa

O corpo enviado para criação e atualização deve conter os campos:

- `titulo`: obrigatório e não pode estar em branco.
- `descricao`: obrigatória e não pode estar em branco.
- `completo`: obrigatório e deve ser booleano.

Exemplo de requisição:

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

Exemplo ilustrativo de resposta de criação:

```json
{
  "id": 1,
  "titulo": "Estudar Spring Boot",
  "descricao": "Revisar desenvolvimento de APIs REST",
  "completo": false
}
```

### Paginação e ordenação

A listagem aceita os parâmetros:

| Parâmetro | Padrão | Descrição |
|---|---:|---|
| `page` | 0 | Índice da página, iniciado em zero. |
| `size` | 20 | Quantidade de itens por página, limitada a 100. |
| `sort` | `id,asc` | Campo e direção da ordenação. |

Exemplo:

```http
GET /api/tarefas?page=0&size=20&sort=id,asc
```

Os campos aceitos para ordenação são `id`, `titulo`, `descricao` e `completo`. Direções reconhecidas: `asc` e `desc`. A resposta utiliza a estrutura de página do Spring Data, incluindo `content`, `totalElements`, `totalPages`, `number` e `size`.

### Exemplos de consulta, atualização e remoção

```http
GET /api/tarefas/1
```

```http
PUT /api/tarefas/1
Content-Type: application/json
```

```json
{
  "titulo": "Estudar Spring Boot",
  "descricao": "Concluir revisão de APIs REST",
  "completo": true
}
```

```http
DELETE /api/tarefas/1
```

A exclusão bem-sucedida retorna HTTP 204 sem corpo. Consultas, atualizações e exclusões de identificadores inexistentes retornam HTTP 404.

## Validação e tratamento de erros

Os campos obrigatórios do corpo da requisição são validados. Dados inválidos podem resultar em HTTP 400. Recursos inexistentes resultam em HTTP 404. Falhas internas são tratadas centralmente e não devem expor detalhes técnicos internos na resposta.

### Identificador de correlação

Cada requisição recebe um identificador de correlação no cabeçalho `X-Correlation-ID`, também devolvido na resposta e disponibilizado para rastreabilidade nos logs.

O cliente pode fornecer seu próprio identificador, desde que contenha de 1 a 64 caracteres alfanuméricos ou os caracteres ponto, sublinhado e hífen. Valores fora desse formato são substituídos por um UUID.

Exemplo:

```http
X-Correlation-ID: requisicao-123
```

## Swagger e OpenAPI

Com a aplicação em execução, acesse a interface interativa:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

A especificação OpenAPI está disponível em:

[http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Actuator

A configuração padrão expõe somente o endpoint de saúde:

```http
GET /actuator/health
```

A resposta não apresenta detalhes internos de saúde. Outros endpoints administrativos do Actuator não fazem parte da exposição padrão da aplicação.

## Testes automatizados

Execute a suíte de testes:

```bash
./mvnw test
```

Para executar o ciclo completo de verificação do Maven:

```bash
./mvnw clean verify
```

Na validação registrada para esta versão do projeto, o comando `./mvnw -B clean verify` foi concluído com `BUILD SUCCESS`: 20 testes executados, sem falhas, erros ou testes ignorados.

## Execução com Docker

O Dockerfile utiliza a imagem Eclipse Temurin 21 JRE e copia o artefato gerado pelo Maven para o container. Gere o JAR antes de construir a imagem:

```bash
./mvnw clean package
docker build -t todolist .
docker run --rm -p 8080:8080 todolist
```

Após a inicialização, a API ficará disponível em:

```text
http://localhost:8080
```

O container utiliza a configuração padrão da aplicação e, consequentemente, o banco H2 em memória.

## Limitações conhecidas

- O banco H2 é em memória; os dados são descartados quando a aplicação é encerrada.
- Não há autenticação ou autorização de usuários implementada.
- O cache é local à instância da aplicação e não representa armazenamento persistente.
- O projeto tem finalidade demonstrativa e não deve ser considerado pronto para produção sem avaliação e implementação dos controles necessários ao ambiente de destino.

## Licença

Não há uma licença de distribuição especificada neste repositório.
