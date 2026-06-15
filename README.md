# API de Gerenciamento de Tarefas (To-Do)

Uma API REST robusta e bem testada para gerenciamento de tarefas, construída com Java 17, Spring Boot 3.2 e JPA/Hibernate. O projeto foi desenvolvido seguindo boas práticas de engenharia de software, incluindo validação de dados, tratamento de exceções, testes unitários e de integração.

## Características Principais

- **CRUD Completo**: Criar, listar, buscar, atualizar e deletar tarefas
- **Filtro por Status**: Filtrar tarefas por status (Pendente, Em Andamento, Concluída)
- **Paginação**: Suporte a paginação com parâmetros `page` e `size`
- **Ordenação**: Ordenar por data de criação ou data de vencimento
- **Validação Robusta**: Validação de dados de entrada com mensagens de erro claras
- **Tratamento de Exceções**: Retorno de status HTTP apropriados (400, 404, 409, 500)
- **Banco de Dados Configurável**: H2 em memória (padrão), MySQL ou PostgreSQL
- **Testes Completos**: Testes unitários e de integração com cobertura dos principais fluxos
- **Documentação Clara**: README com instruções de execução e endpoints disponíveis

## Pré-requisitos

- **Java 17+**: 
- **Maven 3.8+**: 
- **Git** (opcional): Para clonar o repositório

## Como Executar

### 0. Verificar Pré-requisitos

Certifique-se de ter Java 17+ e Maven instalados:

```bash
java -version
mvn -version
```

### 1. Clonar ou Extrair o Projeto

```bash
# Se tiver Git
git clone <url-do-repositorio>
cd inter-todo-api

# Ou extrair o arquivo ZIP
unzip inter-todo-api.zip
cd inter-todo-api
```

### 2. Executar com Maven (Desenvolvimento Local)

```bash
# Compilar o projeto
mvn clean install

# Executar a aplicação
mvn spring-boot:run
```

A aplicação será iniciada em `http://localhost:8080`

### 3. Importar no IntelliJ IDEA

1. Abra o IntelliJ IDEA
2. Clique em **File → Open**
3. Navegue até a pasta `inter-todo-api` e selecione o arquivo `pom.xml`
4. Clique em **Open as Project**
5. Aguarde o IntelliJ indexar os arquivos e baixar as dependências
6. Para executar: clique com botão direito em `TodoApiApplication.java` → **Run**

### 4. Executar Testes

```bash
# Executar todos os testes
mvn test

# Executar testes de um arquivo específico
mvn test -Dtest=TaskServiceTest

# Executar com relatório de cobertura
mvn test jacoco:report
```

### 5. Compilar e Empacotar

```bash
# Gerar arquivo JAR executável
mvn clean package

# Executar o JAR
java -jar target/todo-api-1.0.0.jar
```

## Configuração de Banco de Dados

### H2 (Padrão - Em Memória)

Já configurado por padrão com dados de exemplo pré-carregados. Para acessar o console H2:

```
http://localhost:8080/h2-console
```

**Credenciais:**
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **User Name**: `sa`
- **Password**: (deixar em branco)

**Dados de Exemplo:**
O banco H2 é inicializado automaticamente com 5 tarefas de exemplo:
1. "Implementar autenticação" - Status: PENDENTE
2. "Documentar API" - Status: EM ANDAMENTO
3. "Testes unitários" - Status: CONCLUÍDA
4. "Otimizar queries" - Status: PENDENTE
5. "Deploy em produção" - Status: EM ANDAMENTO

Esses dados são carregados do arquivo `src/main/resources/data.sql` e estão disponíveis imediatamente após iniciar a aplicação.

**Para usar banco persistente em arquivo:**
Altere em `application.properties`:
```properties
spring.datasource.url=jdbc:h2:./data/testdb
```
Isso criará um arquivo `testdb.mv.db` no diretório `data/` que persiste entre execuções.

### MySQL

1. Instale e inicie o MySQL
2. Crie o banco de dados:

```sql
CREATE DATABASE todo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. Atualize `src/main/resources/application-mysql.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/todo_db
spring.datasource.username=root
spring.datasource.password=sua_senha
```

4. Execute com o profile MySQL:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=mysql"
```

### PostgreSQL

1. Instale e inicie o PostgreSQL
2. Crie o banco de dados:

```sql
CREATE DATABASE todo_db;
```

3. Atualize `src/main/resources/application-postgres.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/todo_db
spring.datasource.username=postgres
spring.datasource.password=sua_senha
```

4. Execute com o profile PostgreSQL:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=postgres"
```

## Endpoints da API

### 1. Criar Tarefa

**POST** `/api/tasks`

Cria uma nova tarefa.

**Request Body:**
```json
{
  "title": "Implementar feature X",
  "description": "Descrição detalhada da tarefa",
  "status": "PENDING",
  "dueDate": "2024-12-31T18:00:00"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "title": "Implementar feature X",
  "description": "Descrição detalhada da tarefa",
  "status": "PENDING",
  "dueDate": "2024-12-31T18:00:00",
  "createdAt": "2024-06-12T10:30:00",
  "updatedAt": "2024-06-12T10:30:00"
}
```

**Validações:**
- `title`: Obrigatório, não pode estar vazio
- `status`: Obrigatório, valores válidos: `PENDING`, `IN_PROGRESS`, `COMPLETED`
- `dueDate`: Opcional, formato ISO 8601

**Erros Possíveis:**
- **400 Bad Request**: Dados inválidos ou incompletos

---

### 2. Obter Tarefa por ID

**GET** `/api/tasks/{id}`

Retorna uma tarefa específica pelo ID.

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Implementar feature X",
  "description": "Descrição detalhada da tarefa",
  "status": "PENDING",
  "dueDate": "2024-12-31T18:00:00",
  "createdAt": "2024-06-12T10:30:00",
  "updatedAt": "2024-06-12T10:30:00"
}
```

**Erros Possíveis:**
- **404 Not Found**: Tarefa não encontrada

---

### 3. Listar Tarefas

**GET** `/api/tasks`

Lista todas as tarefas com suporte a filtro, paginação e ordenação.

**Parâmetros de Query:**

| Parâmetro | Tipo | Padrão | Descrição |
|-----------|------|--------|-----------|
| `status` | String | null | Filtrar por status: `PENDING`, `IN_PROGRESS`, `COMPLETED` |
| `page` | Integer | 0 | Número da página (começa em 0) |
| `size` | Integer | 10 | Quantidade de itens por página (máximo: 100) |
| `sortBy` | String | createdAt | Ordenar por: `createdAt` ou `dueDate` |

**Exemplos:**

```bash
# Listar todas as tarefas (primeira página)
GET /api/tasks

# Filtrar por status PENDING
GET /api/tasks?status=PENDING

# Segunda página com 20 itens
GET /api/tasks?page=1&size=20

# Ordenar por data de vencimento
GET /api/tasks?sortBy=dueDate

# Combinado: tarefas em andamento, página 1, 15 itens, ordenadas por vencimento
GET /api/tasks?status=IN_PROGRESS&page=1&size=15&sortBy=dueDate
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Tarefa 1",
      "description": "Descrição 1",
      "status": "PENDING",
      "dueDate": "2024-12-31T18:00:00",
      "createdAt": "2024-06-12T10:30:00",
      "updatedAt": "2024-06-12T10:30:00"
    },
    {
      "id": 2,
      "title": "Tarefa 2",
      "description": "Descrição 2",
      "status": "IN_PROGRESS",
      "dueDate": null,
      "createdAt": "2024-06-12T11:00:00",
      "updatedAt": "2024-06-12T11:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalElements": 2,
  "totalPages": 1,
  "last": true,
  "size": 10,
  "number": 0,
  "sort": {
    "empty": false,
    "sorted": true,
    "unsorted": false
  },
  "numberOfElements": 2,
  "first": true,
  "empty": false
}
```

**Erros Possíveis:**
- **400 Bad Request**: Parâmetros inválidos (página negativa, tamanho fora do intervalo)

---

### 4. Atualizar Tarefa

**PUT** `/api/tasks/{id}`

Atualiza uma tarefa existente. Apenas os campos fornecidos serão atualizados.

**Request Body:**
```json
{
  "title": "Implementar feature X - Atualizado",
  "description": "Nova descrição",
  "status": "IN_PROGRESS",
  "dueDate": "2024-12-25T18:00:00"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Implementar feature X - Atualizado",
  "description": "Nova descrição",
  "status": "IN_PROGRESS",
  "dueDate": "2024-12-25T18:00:00",
  "createdAt": "2024-06-12T10:30:00",
  "updatedAt": "2024-06-12T11:45:00"
}
```

**Erros Possíveis:**
- **400 Bad Request**: Dados inválidos
- **404 Not Found**: Tarefa não encontrada

---

### 5. Deletar Tarefa

**DELETE** `/api/tasks/{id}`

Deleta uma tarefa.

**Response (204 No Content)**

Sem corpo de resposta.

**Erros Possíveis:**
- **404 Not Found**: Tarefa não encontrada

---

## Códigos de Status HTTP

| Código | Descrição |
|--------|-----------|
| **200 OK** | Requisição bem-sucedida |
| **201 Created** | Recurso criado com sucesso |
| **204 No Content** | Recurso deletado com sucesso |
| **400 Bad Request** | Dados inválidos ou incompletos |
| **404 Not Found** | Recurso não encontrado |
| **409 Conflict** | Conflito na operação (não implementado atualmente) |
| **500 Internal Server Error** | Erro interno do servidor |

## Formato de Resposta de Erro

Todos os erros retornam um objeto padronizado:

```json
{
  "status": 404,
  "message": "Tarefa com ID 999 não encontrada",
  "timestamp": "2024-06-12T11:45:00",
  "path": "/api/tasks/999",
  "errors": null
}
```

Para erros de validação:

```json
{
  "status": 400,
  "message": "Erro de validação nos dados enviados",
  "timestamp": "2024-06-12T11:45:00",
  "path": "/api/tasks",
  "errors": [
    "title: Título é obrigatório",
    "status: Status é obrigatório"
  ]
}
```

## Exemplos de Uso com cURL

### Criar Tarefa

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Estudar Spring Boot",
    "description": "Aprender Spring Boot e JPA",
    "status": "PENDING"
  }'
```

### Listar Tarefas

```bash
curl http://localhost:8080/api/tasks
```

### Listar Tarefas com Filtro

```bash
curl "http://localhost:8080/api/tasks?status=PENDING&page=0&size=10"
```

### Obter Tarefa por ID

```bash
curl http://localhost:8080/api/tasks/1
```

### Atualizar Tarefa

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Estudar Spring Boot - Atualizado",
    "status": "IN_PROGRESS"
  }'
```

### Deletar Tarefa

```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

## Decisões Técnicas

### 1. Framework e Stack

O projeto utiliza **Spring Boot 3.2** com **Java 17** como base, escolhido por:

- Maturidade e ampla adoção na indústria
- Excelente suporte a REST APIs
- Integração nativa com JPA/Hibernate para persistência
- Comunidade ativa e documentação abundante

### 2. Arquitetura em Camadas

A aplicação segue o padrão de arquitetura em camadas:

- **Controller**: Recebe requisições HTTP e valida entrada
- **Service**: Contém lógica de negócio e validações
- **Repository**: Acessa dados via JPA
- **Model**: Entidades JPA mapeadas para tabelas

Esta separação promove testabilidade, manutenibilidade e reutilização de código.

### 3. Validação e Tratamento de Exceções

- Validação de entrada com `@Valid` e `@NotBlank` do Jakarta Validation
- Exceções customizadas (`TaskNotFoundException`, `InvalidTaskDataException`)
- `GlobalExceptionHandler` centraliza tratamento de erros
- Respostas de erro padronizadas com `ErrorResponse`

### 4. Banco de Dados

- **H2 em memória** como padrão para desenvolvimento rápido
- Suporte a **MySQL** e **PostgreSQL** via profiles Spring
- JPA/Hibernate para ORM, reduzindo SQL manual
- Migrations automáticas com `ddl-auto=create-drop` (desenvolvimento)

### 5. Paginação e Filtros

- Implementação via `Spring Data JPA` com `Pageable`
- Suporte a ordenação por `createdAt` ou `dueDate`
- Validação de parâmetros (página >= 0, size entre 1-100)

### 6. Testes

- **Testes Postman**: importar os cURL que está na pasta resources de nome de aquivo CURL-Commands.txt
- **Testes Unitários**: Isolam componentes com Mockito
- **Testes de Integração**: Testam fluxos completos com `@SpringBootTest`
- Cobertura dos principais cenários: sucesso, validação, não encontrado, etc.
- Execução com `mvn test`

### 7. DTOs (Data Transfer Objects)

- `TaskDTO`: Para entrada de dados (criação/atualização)
- `TaskResponseDTO`: Para resposta padronizada
- Desacoplam a API da entidade JPA

## Troubleshooting

### Erro: "Port 8080 already in use"

```bash
# Mudar a porta na execução
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Ou no arquivo application.properties
server.port=8081
```

### Erro: "Cannot connect to database"

Verifique:
- Banco de dados está rodando
- Credenciais estão corretas em `application.properties`
- URL de conexão está correta

### Testes falhando

```bash
# Limpar cache e recompilar
mvn clean test

# Executar com mais verbosidade
mvn test -X
```

## Dependências Principais

| Dependência | Versão | Propósito |
|-------------|--------|----------|
| Spring Boot Web | 3.2.0 | Framework web |
| Spring Data JPA | 3.2.0 | ORM e persistência |
| Spring Validation | 3.2.0 | Validação de dados |
| H2 Database | Latest | Banco em memória |
| MySQL Connector | 8.0.33 | Driver MySQL |
| PostgreSQL Driver | 42.7.1 | Driver PostgreSQL |
| JUnit 5 | Latest | Framework de testes |
| Mockito | Latest | Mocking para testes |

## Próximos Passos

Melhorias futuras podem incluir:

- Autenticação e autorização (JWT, OAuth2)
- Documentação Swagger/OpenAPI
- Caching com Redis
- Logs estruturados com SLF4J
- Métricas com Micrometer
- Containerização com Docker
- CI/CD com GitHub Actions

## Licença

Este projeto é fornecido como está, sem garantias.

## Suporte

Para dúvidas ou problemas, consulte a documentação do Spring Boot:
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Jakarta Validation](https://jakarta.ee/specifications/validation/)
