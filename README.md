# Sprint Planning Agent using Spring AI

An AI-powered sprint planning backend built with **Spring Boot, Spring AI, Google Gemini, PostgreSQL, and pgvector**.

The main feature is an Agile Sprint Planning Agent that uses Spring AI tool/function calling to inspect a product backlog, evaluate team velocity, estimate story complexity, check dependencies, and recommend stories for the next sprint.

## Features

- 🤖 Google Gemini integration through Spring AI
- 📋 Sprint backlog management
- 🧠 AI-powered sprint planning
- 🔧 Spring AI tool/function calling
- 📊 Team velocity analysis
- 🎯 Story point estimation
- 🔗 Dependency checking
- 🧩 Similar-story lookup for estimation
- 🗄️ PostgreSQL persistence
- 🔎 pgvector support for vector search/RAG features
- 💬 Chat memory and Spring AI advisors
- 🛡️ PII-redaction advisor
- 📄 Document/RAG endpoints
- 📝 Code review and ticket analysis endpoints
- 📑 Resume analysis functionality

## Tech Stack

- Java 17
- Spring Boot
- Spring AI
- Google Gemini
- Maven
- PostgreSQL 16
- pgvector
- Spring Data JPA
- JDBC
- Lombok
- Docker / Docker Compose

## Project Structure

```text
ai-chatbot/
├── src/
│   ├── main/
│   │   ├── java/com/springai/ai_chatbot/
│   │   │   ├── advisor/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── docker-compose.yml
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## Prerequisites

Install:

- Java 17+
- Docker Desktop
- Git

The Maven wrapper included in the project can be used instead of installing Maven separately.

You also need a Google Gemini API key.

## Configuration

The project does **not** store the Gemini API key in source code.

`application.properties` uses:

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
```

Set the environment variable before starting the application.

### Windows PowerShell

For the current terminal session:

```powershell
$env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
```

To save it as a Windows user environment variable:

```powershell
[Environment]::SetEnvironmentVariable(
    "GEMINI_API_KEY",
    "YOUR_GEMINI_API_KEY",
    "User"
)
```

Restart VS Code after creating a persistent environment variable.

### PostgreSQL configuration

The application defaults to:

```text
Database: ai_ecommerce
Username: admin
Password: admin123
Host: localhost
Port: 5432
```

These values are intended for local development and can be overridden with:

```text
DATABASE_URL
POSTGRES_USER
POSTGRES_PASSWORD
```

For example:

```powershell
$env:POSTGRES_USER="admin"
$env:POSTGRES_PASSWORD="your-password"
```

## Start PostgreSQL with pgvector

From the project root:

```powershell
docker compose up -d
```

Check the container:

```powershell
docker ps
```

Stop it with:

```powershell
docker compose down
```

To remove the database volume as well:

```powershell
docker compose down -v
```

> `docker compose down -v` permanently deletes the PostgreSQL data stored in the Docker volume.

## Run the application

Using the Maven wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or build and run:

```powershell
.\mvnw.cmd clean package
java -jar target/ai-chatbot-0.0.1-SNAPSHOT.jar
```

The application runs on:

```text
http://localhost:8081
```

## Sprint Planning API

### Get backlog

```http
GET /api/sprint/backlog
```

Returns stories currently in the `TODO` state.

### Plan a sprint

```http
POST /api/sprint/plan
Content-Type: application/json
```

Request:

```json
{
  "userQuery": "Plan the next sprint based on team velocity and backlog priority."
}
```

The AI agent uses its available tools to reason about the backlog and produce a sprint recommendation.

### Reload sample stories

```http
POST /api/sprint/stories/reload
```

This clears the current stories and reloads the sample sprint data.

## Sprint Planning Agent Tools

The agent can use tools for:

1. Fetching backlog stories
2. Finding similar completed stories
3. Calculating team velocity
4. Analyzing story complexity
5. Checking story dependencies
6. Recommending stories based on team capacity

The planning workflow uses Fibonacci story points:

```text
1, 2, 3, 5, 8, 13
```

The agent is instructed to warn when a sprint appears overcommitted and to suggest breaking down highly complex stories.

## Other APIs

The project also contains Spring AI examples/features for:

- Basic chat: `/api/chat`
- Streaming responses: `/api/stream`
- Conversation memory: `/api/conversation`
- Code review: `/api/code-review`
- RAG/document processing: `/api/docs`
- Function calling: `/api/support`
- Ticket analysis: `/api/tickets`
- Resume analysis: `/api/resume`

These additional modules are included in the codebase but the primary customization in this repository is the Sprint Planning Agent.

## Security

Never commit API keys, passwords, or other secrets.

The repository intentionally uses environment variables for Gemini credentials:

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
```

If a secret has ever been committed to Git or pushed to a public repository, revoke/rotate it rather than relying only on deleting it from the latest source code.

## Development Notes

This project uses `spring.jpa.hibernate.ddl-auto=update` for local development. For production deployments, use a controlled database migration strategy such as Flyway or Liquibase.

The PostgreSQL credentials in `docker-compose.yml` have local-development defaults. Override them through environment variables for environments where stronger credentials are required.

## License

Add a license here if you decide to distribute the project publicly under a specific open-source license.
