# Spring AI Enterprise Knowledge Assistant

A production-structured enterprise backend built with **Java 21**, **Spring Boot 4.x**, **Spring AI**, **PostgreSQL (`pgvector`)**, and **Spring Security (JWT)**. It provides both general architectural Q&A (with relational history persistence) and Retrieval-Augmented Generation (RAG) over private company documents using local Large Language Models via **Ollama**.

## Tech Stack
* **Language:** Java 21 LTS (`record` DTOs, Streams, Pattern Matching)
* **Framework:** Spring Boot 4.x, Spring Web, Spring Data JPA (Hibernate)
* **Security:** Spring Security, Stateless JWT (`jjwt`), `BCryptPasswordEncoder`, Role-Based Access Control (`ROLE_ADMIN` / `ROLE_USER`)
* **AI & Vector Search:** Spring AI (`ChatClient`, Structured Outputs, `PgVectorStore`), Local Ollama (`qwen2.5:1.5b` + `nomic-embed-text`)
* **Database & Infrastructure:** PostgreSQL 16 + `pgvector` (Docker)
* **Build Tool:** Maven

---

## Architecture & Project Structure

```text
src/main/java/com/example/springaihello
├── controller
│   ├── AuthController.java        # User registration & JWT login endpoints
│   ├── AiController.java          # General AI Q&A and PostgreSQL chat history endpoints
│   └── KnowledgeController.java   # RAG document ingestion (ADMIN) & grounded Q&A endpoints
├── service
│   ├── AuthService.java           # BCrypt password hashing & JWT issuance
│   ├── AiAssistantService.java    # @Transactional chat orchestration & history queries
│   └── KnowledgeBaseService.java  # TokenTextSplitter chunking, pgvector search & Structured Outputs
├── entity
│   ├── AppUser.java               # UserDetails JPA entity (app_users table)
│   └── ChatHistory.java           # JPA entity for persisted conversations (chat_history table)
├── repository
│   ├── AppUserRepository.java     # Spring Data JPA repository for authentication
│   └── ChatHistoryRepository.java # Derived query methods for sorted/filtered history
├── security
│   ├── SecurityConfig.java        # Stateless SecurityFilterChain & role-based URL rules
│   ├── JwtAuthFilter.java         # OncePerRequestFilter validating Bearer tokens
│   └── JwtService.java            # HMAC-SHA256 token generation & claim verification
├── dto
│   ├── AuthRequest.java           # Validated registration/login request record
│   ├── AuthResponse.java          # JWT token response record
│   ├── AskRequest.java            # Validated AI prompt request record
│   ├── AskResponse.java           # Persisted AI response record
│   ├── IngestRequest.java         # Knowledge base document ingestion record
│   └── GroundedAnswer.java        # Structured Output record mapped directly from LLM JSON
└── exception
    ├── ErrorResponse.java         # Standardized error payload record
    └── GlobalExceptionHandler.java # Centralized @RestControllerAdvice exception handling

Prerequisites & Local Setup

1. Java 21 LTS installed with JAVA_HOME configured.
2. Docker Desktop running PostgreSQL 16 with pgvector:
docker run -d --name spring-ai-db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=aidb \
  -p 5432:5432 pgvector/pgvector:pg16
3.Ollama running locally with the chat and embedding models pulled:
ollama pull qwen2.5:1.5b
ollama pull nomic-embed-text
4.Clone & Run:
git clone https://github.com
cd spring-ai-assistant
./mvnw spring-boot:run

API Endpoints


1. Authentication (Public)


Method	Endpoint	Description
POST
	/api/v1/auth/register	Register a new user (USER or ADMIN) and receive a JWT token
POST
	/api/v1/auth/login	Authenticate existing credentials and receive a JWT token


2. General AI Assistant (ROLE_USER or ROLE_ADMIN)

(Requires Authorization: Bearer <token> header)

Method	Endpoint	Description
POST
	/api/v1/ai/ask	Ask a question and persist the Q&A in PostgreSQL (chat_history)
GET
	/api/v1/ai/history?topic=...	Retrieve saved conversation history sorted newest-first


3. Enterprise RAG Knowledge Base

(Requires Authorization: Bearer <token> header)

Method	Endpoint	Access	Description
POST
	/api/v1/kb/ingest	ROLE_ADMIN	Chunk, embed (768d), and store documents in pgvector
GET
	/api/v1/kb/ask?question=...	Authenticated	Semantic vector search + structured GroundedAnswer JSON
Check off Lesson 5 and Lesson 6 at the bottom of your README.md and add docker compose up --build -d under Quick Start.