# Cadastro de Beneficiarios de Plano de Saude

API REST de estudo para manter o cadastro de beneficiarios e seus documentos.
Exercicio de um curso, desenvolvido de forma incremental para estudo e revisao.

## Requisitos do exercicio

- Cadastrar um beneficiario junto com seus documentos.
- Listar todos os beneficiarios.
- Listar os documentos de um beneficiario a partir do seu id.
- Atualizar os dados cadastrais de um beneficiario.
- Remover um beneficiario.
- Banco relacional, documentacao com Swagger e autenticacao (opcional).

## Status

- [x] **Checkpoint 1 — Projeto**: Spring Boot 4.1.3, Java 21, Maven, PostgreSQL em
  Docker e Flyway configurados.
- [x] **Checkpoint 2 — Entidades e tabelas**: `Beneficiario` (concreta) e `Documento` com
  relacionamento 1:N unidirecional, cascata e `orphanRemoval`; enum `TipoDocumento`; datas
  por auditoria do Spring Data; migracao `V1` do Flyway. 8 testes (4 contra o PostgreSQL).
- [x] **Checkpoint 3 — Repositorio**: `BeneficiarioRepository` (Spring Data) com consulta dos
  documentos por id do beneficiario. Listagem sem carregar documentos (lazy). 5 testes.
- [x] **Checkpoint 4 — Service**: `BeneficiarioService` com `@Transactional`,
  `BeneficiarioNaoEncontradoException` e records de entrada da camada `application`.
  7 testes (4 com Mockito e 3 de integracao contra o PostgreSQL).
- [x] **Checkpoint 5 — Controller e DTOs**: `BeneficiarioController` com os 5 endpoints,
  DTOs de entrada/saida e Bean Validation (inclusive nos documentos aninhados). 10 testes
  com `@WebMvcTest`.
- [x] **Checkpoint 6 — Erros**: `ApiExceptionHandler` com `ProblemDetail` (404, 400 com erro
  por campo e 500 generico sem vazar detalhes). 4 testes.
- [x] **Checkpoint 7 — Swagger e README**: operacoes documentadas com springdoc.
- [ ] **Checkpoint 8**: autenticacao e autorizacao (opcional).

## Endpoints

| Metodo | URL | Descricao | Sucesso |
|---|---|---|---|
| POST | `/beneficiarios` | Cadastra um beneficiario com seus documentos (ao menos um) | 201 + `Location` |
| GET | `/beneficiarios` | Lista os beneficiarios (sem documentos) | 200 |
| GET | `/beneficiarios/{id}/documentos` | Lista os documentos de um beneficiario | 200 |
| PUT | `/beneficiarios/{id}` | Atualiza nome, telefone e data de nascimento | 200 |
| DELETE | `/beneficiarios/{id}` | Remove o beneficiario e seus documentos | 204 |

Erros seguem o formato `ProblemDetail` (RFC 9457): `404` quando o id nao existe, `400` com o
mapa `errors` (campo -> mensagem) e `500` generico.

Exemplo de cadastro:

```json
{
  "nome": "Ana Souza",
  "telefone": "11999990000",
  "dataNascimento": "1990-05-20",
  "documentos": [
    { "tipoDocumento": "CPF", "descricao": "123.456.789-00" }
  ]
}
```

Valores de `tipoDocumento`: `CPF`, `RG`, `CNH`, `CERTIDAO_NASCIMENTO`, `CARTEIRA_PLANO`.

## Premissas

- Todos os campos do cadastro sao obrigatorios e todo beneficiario tem ao menos um documento.
- As datas de inclusao e atualizacao sao preenchidas automaticamente.
- A autenticacao (opcional no enunciado) nao foi implementada.

## Stack

| Area | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.1.3 |
| Banco | PostgreSQL 17 (Docker) |
| Migracoes | Flyway |
| Persistencia | Spring Data JPA |
| API | Spring MVC, Bean Validation e Springdoc OpenAPI |
| Build | Maven Wrapper |

## Pre-requisitos

- JDK 21
- Docker com Docker Compose
- Git

## Executar

No PowerShell, a partir da raiz do projeto:

```powershell
docker compose up -d
./mvnw.cmd spring-boot:run
```

Com a aplicacao rodando, o Swagger UI fica em `http://localhost:8080/swagger-ui.html`
e o JSON da especificacao em `http://localhost:8080/v3/api-docs`.

O banco usa credenciais ficticias de desenvolvimento, definidas em `compose.yaml` e
`application.properties`.

## Banco de dados

| Comando | Efeito |
|---|---|
| `docker compose stop` | Para o banco e mantem os dados |
| `docker compose down` | Remove o container e mantem os dados (volume) |
| `docker compose down -v` | Remove o container **e apaga os dados** |

## Verificar

Com o banco no ar:

```powershell
./mvnw.cmd verify
```
