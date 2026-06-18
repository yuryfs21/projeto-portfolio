# Portfólio de Projetos

API REST para gestão do portfólio de projetos de uma empresa, com controle de equipe, orçamento, risco e status.

---

## Funcionalidades

- CRUD completo de projetos com paginação, ordenação e filtros.
- Controle de fluxo de status com transições validadas.
- Classificação de risco calculada dinamicamente a partir de orçamento e prazo.
- Cadastro e consulta de membros via API externa mockada.
- Associação de membros (funcionários) aos projetos, com limites de alocação.
- Relatório consolidado do portfólio.
- Documentação via Swagger/OpenAPI.
- Segurança básica com Spring Security (Basic Auth em memória).

---

## Tecnologias

- Java 21
- Spring Boot 3 (Web, Data JPA, Security, Validation)
- Hibernate / JPA
- PostgreSQL
- MapStruct
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, AssertJ
- JaCoCo
- Docker / Docker Compose

---

## Documentação da API (Swagger)

Com a aplicação no ar:

```
http://localhost:8080/swagger-ui.html
```

Use o botão **Authorize** para informar as credenciais (Basic Auth). Por padrão: `admin` / `admin123`.

---

## Testes e cobertura

```bash
# Executa os testes unitários
mvn test

# Executa os testes e valida o gate de cobertura (mínimo 70% nas regras de negócio)
mvn verify
```

O JaCoCo gera o relatório em `target/site/jacoco/index.html`. A verificação de cobertura é aplicada sobre o pacote de regras de negócio (`service`), com mínimo de 70% de linhas cobertas.

---

## Arquitetura

A solução segue uma separação clara de responsabilidades:

- **controller** — exposição dos endpoints REST.
- **service** — regras de negócio (camada central).
- **repository** — acesso a dados via Spring Data JPA.
- **integration** — sistema externo mockado de membros.
- **mapper** — conversão entre entidades e DTOs (MapStruct).
- **dto** — contratos de entrada e saída.
- **entity** — entidades e enums de domínio.
- **config** — segurança e OpenAPI.
- **exception** — exceções de domínio e tratamento global.

---

## Endpoints

### Membros (sistema externo mockado)

```http
POST   /members          # cria um membro (nome + atribuição)
GET    /members/{id}     # consulta um membro
```

### Projetos

```http
POST   /projects                          # cria projeto (inicia em EM_ANALISE)
GET    /projects                          # lista com paginação e filtros (nome, status, gerenteId)
GET    /projects/{id}                     # consulta por id
PUT    /projects/{id}                     # atualiza
DELETE /projects/{id}                     # exclui (bloqueado em INICIADO/EM_ANDAMENTO/ENCERRADO)
PATCH  /projects/{id}/status              # altera status respeitando o fluxo
POST   /projects/{id}/members/{membroId}  # associa membro
DELETE /projects/{id}/members/{membroId}  # remove membro
GET    /projects/portfolio-summary        # relatório consolidado
```