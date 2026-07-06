# RAG Q&A Service

A small but real-world microservice: upload documents, ask questions in plain
language, get answers grounded in *your* content instead of a model's guesses.
This is [Retrieval-Augmented Generation (RAG)](https://en.wikipedia.org/wiki/Retrieval-augmented_generation),
the pattern behind most production "chat with your docs" features in 2026.

Built with **Java 21, Spring Boot 3, Spring AI, and pgvector** — chosen because
Spring AI + LLM integration is currently one of the most in-demand additions
to a Java developer's skill set, on top of the Spring Boot fundamentals that
already dominate backend job postings.

## Why this project exists

Two goals, one repo:

1. **Portfolio piece** — a complete, working Java service (not a tutorial
   snippet) covering REST APIs, persistence, security, containerization, and
   automated tests.
2. **Learning vehicle** — the RAG pipeline is written out explicitly
   (see `QaService`) rather than hidden behind a single library call, so the
   mechanics are visible: embed → search → augment prompt → generate.

## Architecture

```
                 ┌─────────────────────┐
   multipart     │  DocumentController │
   file  ───────▶│  POST /api/documents│
                 └──────────┬──────────┘
                            │
                            ▼
                 ┌─────────────────────────┐
                 │ DocumentIngestionService│
                 │  1. Tika parses the file│
                 │  2. TokenTextSplitter   │
                 │     chunks it           │
                 │  3. tag chunks w/ docId │
                 └──────────┬──────────────┘
                            │ embed + store
                            ▼
                 ┌─────────────────────┐        ┌────────────┐
                 │   pgvector (Postgres)│◀──────▶│ EmbeddingModel│
                 └─────────────────────┘        └────────────┘
                            ▲
                            │ similaritySearch(question)
                            │
                 ┌─────────────────────┐
   question ────▶│    QaController     │
                 │   POST /api/qa      │
                 └──────────┬──────────┘
                            ▼
                 ┌─────────────────────┐        ┌────────────┐
                 │      QaService      │───────▶│  ChatModel │
                 │ retrieve → augment  │        │ (LLM call) │
                 │      → generate     │◀───────┘            │
                 └─────────────────────┘        └────────────┘
```

Security is a Spring OAuth2 Resource Server (JWT) in front of `/api/**`,
switched off for a `local`/`dev` profile so the repo is easy to demo.

## Project layout

```
src/main/java/com/umasharma/ragqa/
├── RagQaServiceApplication.java
├── config/
│   ├── SecurityConfig.java      # profile-based: open locally, JWT in prod
│   ├── ChatClientConfig.java
│   └── OpenApiConfig.java
├── controller/
│   ├── DocumentController.java  # upload / list / delete documents
│   └── QaController.java        # ask a question
├── service/
│   ├── DocumentIngestionService.java  # parse -> chunk -> embed -> store
│   └── QaService.java                # retrieve -> augment -> generate
├── model/                        # DTOs + the DocumentMetadata JPA entity
└── repository/
```

## Running it

### Option A — fully local, no API keys (Ollama)

```bash
docker compose up -d postgres ollama
docker exec ragqa-ollama ollama pull llama3.1
docker exec ragqa-ollama ollama pull nomic-embed-text

mvn spring-boot:run   # profile defaults to "local"
```

### Option B — everything in Docker

```bash
docker compose up --build
# then, once, pull the Ollama models as shown above
```

### Option C — OpenAI instead of Ollama

```bash
export OPENAI_API_KEY=sk-...
export EMBEDDING_DIMENSIONS=1536   # text-embedding-3-small's dimension
mvn spring-boot:run -Dspring-boot.run.profiles=openai
```

> pgvector's column dimension is fixed when the table is first created —
> decide which embedding model you're using *before* the first run, or drop
> the `vector_store` table if you switch later.

### Try it

```bash
curl -F "file=@handbook.txt" http://localhost:8080/api/documents

curl -X POST http://localhost:8080/api/qa \
  -H "Content-Type: application/json" \
  -d '{"question":"How many vacation days do employees get?"}'
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Going to production

Set `SPRING_PROFILES_ACTIVE=prod` and `OAUTH2_ISSUER_URI` to a real OpenID
Connect provider (Keycloak, Auth0, Azure AD / Entra ID, Okta...) — every
`/api/**` request then requires a valid Bearer JWT. This mirrors the
OAuth2/SSO patterns from typical enterprise .NET/Java environments, just on
the Java side.

## Testing

```bash
mvn test
```

`QaServiceTest` and `DocumentIngestionServiceTest` mock the `VectorStore` and
`ChatClient` so they run instantly, with no database, no model, and no cost —
they check the *pipeline wiring* (what gets sent where), not model output
quality.

## What to learn / extend next

- Swap `TokenTextSplitter` defaults for a chunk size tuned to your documents.
- Add a `QuestionAnswerAdvisor`-based version of `QaService` and compare it
  to the explicit version here.
- Add streaming responses (`chatClient.prompt()...stream()`) for a
  ChatGPT-style typing effect.
- Add conversation memory (`MessageChatMemoryAdvisor`) for multi-turn chat.
- Swap Postgres/pgvector for another Spring AI-supported store (Redis,
  Qdrant, Weaviate) to see how the abstraction holds up.

## Note on this build

This project was scaffolded in a sandbox without Maven or a JDK ≥ 17
available, so it hasn't been compiled here. The included GitHub Actions
workflow (`.github/workflows/ci.yml`) builds and tests it with JDK 21 on
every push — check the Actions tab after pushing to confirm a green build,
and open an issue/fix forward if anything needs adjusting for the exact
Spring AI version you land on (the Spring AI API has moved fast across 2025-2026
releases).
