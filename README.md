# Spring AI Enterprise Assistant

A production-structured REST API built with **Java 21**, **Spring Boot**, and **Spring AI** that integrates local Large Language Models (via **Ollama**) using a clean 3-layer enterprise architecture.

## Tech Stack
* **Language:** Java 21 LTS (Records, Pattern Matching)
* **Framework:** Spring Boot 4.x, Spring Web
* **AI Integration:** Spring AI (`ChatClient` API) + Local Ollama (`qwen2.5:1.5b`)
* **Validation & Error Handling:** Jakarta Bean Validation (`@Valid`), `@RestControllerAdvice`
* **Build Tool:** Maven

---

## Architecture & Project Structure

```text
src/main/java/com/example/springaihello
├── controller
│   └── AiController.java          # REST endpoints & HTTP request validation
├── service
│   └── AiAssistantService.java    # Business logic & Spring AI ChatClient orchestration
├── dto
│   ├── AskRequest.java            # Immutable Java record for incoming JSON payloads
│   └── AskResponse.java           # Immutable Java record for structured API responses
└── exception
    ├── ErrorResponse.java         # Standardized error payload record
    └── GlobalExceptionHandler.java # Centralized @RestControllerAdvice exception handling
```

---

## Prerequisites & Local Setup

1. **Java 21 LTS** installed with `JAVA_HOME` configured.
2. **Ollama** installed and running locally with the chat model pulled:
   ```bash
   ollama pull qwen2.5:1.5b
   ```
3. **Clone & Run the Application:**
   ```bash
   git clone https://github.com
   cd spring-ai-assistant
   ./mvnw spring-boot:run
   ```

---

## API Documentation

### Ask AI Assistant
Generates a concise architectural answer grounded in the requested topic.

* **Endpoint:** `POST /api/v1/ai/ask`
* **Content-Type:** `application/json`

#### Sample Request (`200 OK`)
```json
{
  "prompt": "Why is constructor injection preferred over field injection in Spring?",
  "topic": "Spring Core"
}
```

#### Sample Response
```json
{
  "topic": "Spring Core",
  "question": "Why is constructor injection preferred over field injection in Spring?",
  "answer": "Constructor injection promotes immutability, makes dependencies explicit, and allows classes to be unit-tested easily without a Spring container.",
  "timestamp": "2026-12-04T10:33:00Z"
}
```

#### Validation Error Response (`400 Bad Request`)
Sending a blank or overly short prompt automatically triggers centralized validation handling:
```json
{
  "status": 400,
  "error": "Validation Failed",
  "fieldErrors": {
    "prompt": "Prompt must be between 3 and 1000 characters"
  },
  "timestamp": "2026-12-04T10:35:00Z"
}
```

---

## Learning Roadmap Progress
- [x] **Phase 1 (Lesson 1):** 3-Layer REST API, Java 21 `record` DTOs, Jakarta Validation & `@RestControllerAdvice`
- [ ] **Phase 1 (Lesson 2):** PostgreSQL persistence with Spring Data JPA & Hibernate
- [ ] **Phase 2:** Spring Security + JWT Authentication
- [ ] **Phase 3:** Retrieval-Augmented Generation (RAG) with PostgreSQL `pgvector`

- [x] Phase 1 (Lesson 2): PostgreSQL persistence with Spring Data JPA & Hibernate