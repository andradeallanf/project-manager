# Project Manager

API REST para gestão de projetos e alocação de membros, construída com Spring Boot 3.3, Java 21 e PostgreSQL. Implementa máquina de estados de status do projeto, classificação automática de risco, integração com uma API externa (mock) de membros e relatórios agregados de portfólio.

## Stack

- Java 21
- Spring Boot 3.3.5 (Web, Data JPA, Security, Validation)
- PostgreSQL 16 (runtime) / H2 (disponível para execução local sem Docker)
- Springdoc OpenAPI 2.6 (Swagger UI)
- Maven (via wrapper `mvnw`)
- JaCoCo (cobertura de testes)
- JUnit 5 + Mockito + AssertJ

## Estrutura do projeto

```
src/main/java/com/af/projectManager
├── ProjectManagerApplication.java
├── config/              # SecurityConfig, OpenApiConfig
├── controller/          # ProjectController, ReportController
├── domain/              # Entidades JPA e enums (Project, Member, ProjectStatus, RiskLevel, MemberRole)
├── dto/                 # Records de request/response e filtros
├── exception/           # GlobalExceptionHandler e exceções customizadas
├── external/            # MembersApiClient + MockExternalMembersController
├── mapper/              # ProjectMapper
├── repository/          # ProjectRepository, MemberRepository, ProjectSpecifications
└── service/             # ProjectService, MemberService, ReportService,
                         # RiskClassificationService, StatusTransitionValidator
```

## Pré-requisitos

- JDK 21
- Docker + Docker Compose (para subir o PostgreSQL)
- Maven Wrapper (`./mvnw` já incluído no repositório)

## Como rodar

### 1. Subir o PostgreSQL via Docker

```bash
docker compose up -d
```

O container expõe o Postgres em `localhost:5434` (mapeado de `5432` interno), banco `project_manager`, usuário/senha `pmdba/pmdba`.

### 2. Rodar a aplicação

**Linux/macOS:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```bash
mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

### 3. Acessar o Swagger UI

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Autenticação

A API usa **HTTP Basic Auth**. Usuários em memória (definidos em `SecurityConfig`):

| Usuário | Senha | Role  |
|---------|-------|-------|
| admin   | admin | ADMIN |
| user    | user  | USER  |

Endpoints públicos (sem auth): `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**`.

## Configuração

Variáveis de ambiente (com defaults):

| Variável        | Default                                              | Descrição                       |
|-----------------|------------------------------------------------------|---------------------------------|
| `DB_URL`        | `jdbc:postgresql://localhost:5434/project_manager`   | URL JDBC do banco               |
| `DB_USERNAME`   | `pmdba`                                              | Usuário do banco                |
| `DB_PASSWORD`   | `pmdba`                                              | Senha do banco                  |

A URL da API externa de membros está em `application.yml` (`project-manager.members-api.base-url`) e por padrão aponta para o próprio mock interno (`http://localhost:8080/external/api`).
