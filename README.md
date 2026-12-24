# IntelliAssist AI

**An AI-Powered Software Development Assistant Using Spring AI and Ollama**

IntelliAssist AI is a simple, beginner-friendly Java Spring Boot REST API application that helps software developers understand code, analyze bugs, generate code snippets, review code quality, and answer programming questions using a locally hosted Ollama language model.

Submitted and generated code is **never executed**; all responses are produced purely through static prompt-based AI analysis.

---

## Technologies Used

- **Java 17**
- **Spring Boot 3.5.15**
- **Spring AI 1.1.8** (managed via the official `spring-ai-bom`)
- **Ollama** (`spring-ai-starter-model-ollama`) with default model `qwen2.5:3b`
- **Maven & Maven Wrapper** (`mvnw`, `mvnw.cmd`)
- **Spring Web** (REST APIs)
- **Jakarta Validation** (request payload validation)
- **JUnit 5 & Mockito** (unit and slice tests)
- **SLF4J / Logback** (basic application logging)
- **Postman** (manual API testing)

---

## Architecture

The project follows a clean, layered architecture:

```text
src/main/java/com/intelliassist/ai/
├── IntelliAssistAiApplication.java
├── config/
│   └── AiClientConfig.java
├── controller/
│   └── AiAssistantController.java
├── dto/
│   ├── AiResponse.java
│   ├── ChatRequest.java
│   ├── CodeRequest.java
│   ├── DebugRequest.java
│   ├── ErrorResponse.java
│   └── GenerateRequest.java
├── exception/
│   ├── AiServiceException.java
│   └── GlobalExceptionHandler.java
└── service/
    └── AiAssistantService.java
```

### Layer Responsibilities

1. **Controller (`controller`)**: Exposes the five REST endpoints under `/api/ai`, validates incoming JSON bodies using `@Valid`, logs incoming requests, and returns HTTP responses.
2. **Service (`service`)**: Uses Spring AI's `ChatClient` to send task-specific system and user prompts to Ollama and returns a consistent `AiResponse` DTO.
3. **DTO (`dto`)**: Java 17 `record` classes defining validated request payloads and consistent success/error JSON responses.
4. **Configuration (`config`)**: Registers the `ChatClient` bean configured automatically from `application.properties`.
5. **Exception Handling (`exception`)**: `GlobalExceptionHandler` (`@RestControllerAdvice`) translates validation errors, malformed JSON, unsupported HTTP methods, missing endpoints, and Ollama connectivity issues into consistent `ErrorResponse` JSON objects.

---

## Prerequisites

- **Java 17 JDK** installed and configured on your `PATH` (`java -version`)
- **Ollama** installed locally
- **Maven 3.9+** (optional — the included Maven Wrapper `./mvnw` / `mvnw.cmd` works without a global Maven installation)
- **Postman** (or `curl`) for testing the REST endpoints

---

## Ollama Installation and Model Setup

1. **Install Ollama**:
   - **macOS / Windows**: Download the installer from [https://ollama.com/download](https://ollama.com/download) and run it.
   - **Linux**: Run:
     ```bash
     curl -fsSL https://ollama.com/install.sh | sh
     ```

2. **Start the Ollama server** (if it is not already running as a background service):
   ```bash
   ollama serve
   ```
   By default, Ollama listens on `http://localhost:11434`.

3. **Download the default model (`qwen2.5:3b`)**:
   ```bash
   ollama pull qwen2.5:3b
   ```

4. **Verify the model is available**:
   ```bash
   ollama list
   ```

### Changing the Model or Ollama URL

Edit `src/main/resources/application.properties`:

```properties
spring.application.name=IntelliAssist AI
server.port=8080

spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen2.5:3b
spring.ai.ollama.chat.options.temperature=0.3
spring.ai.ollama.init.pull-model-strategy=never

logging.level.root=INFO
logging.level.com.intelliassist.ai=INFO
```

You can also override properties at runtime, for example:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.ai.ollama.chat.options.model=llama3.2:3b"
```

---

## How to Run the Application

From inside the `IntelliAssistAI` directory:

### Using Maven Wrapper (Recommended)

- **macOS / Linux**:
  ```bash
  ./mvnw spring-boot:run
  ```
- **Windows (Command Prompt / PowerShell)**:
  ```cmd
  mvnw.cmd spring-boot:run
  ```

### Using a Globally Installed Maven

```bash
mvn spring-boot:run
```

### Building and Running the Unit Tests

```bash
./mvnw clean verify
```

Or run the packaged JAR directly after building:

```bash
./mvnw clean package
java -jar target/intelliassist-ai-1.0.0.jar
```

The API will be available at `http://localhost:8080`.

---

## API Endpoints

All endpoints accept `Content-Type: application/json` and return a consistent JSON structure.

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/ai/chat` | Ask a software development question. |
| `POST` | `/api/ai/explain` | Explain source code in simple language. |
| `POST` | `/api/ai/debug` | Analyze code (and optional error message) for bugs and fixes. |
| `POST` | `/api/ai/generate` | Generate source code from a natural-language description. |
| `POST` | `/api/ai/review` | Review code for readability, structure, errors, and improvements. |

### 1. AI Developer Chat — `POST /api/ai/chat`

**Request:**
```json
{
  "question": "What is the difference between a List and a Set in Java?"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "task": "chat",
  "model": "qwen2.5:3b",
  "response": "A List allows duplicate elements and preserves insertion order, while a Set stores only unique elements and generally does not guarantee insertion order unless you use LinkedHashSet or TreeSet.",
  "timestamp": "2026-12-23T20:00:00Z"
}
```

### 2. Code Explainer — `POST /api/ai/explain`

`language` is optional.

**Request:**
```json
{
  "language": "Java",
  "code": "public int factorial(int n) { return (n <= 1) ? 1 : n * factorial(n - 1); }"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "task": "explain",
  "model": "qwen2.5:3b",
  "response": "This recursive method computes the factorial of an integer n. If n is 1 or less, it returns 1 as the base case. Otherwise, it multiplies n by the factorial of n - 1.",
  "timestamp": "2026-12-23T20:01:00Z"
}
```

### 3. Bug Analyzer — `POST /api/ai/debug`

`errorMessage` and `language` are optional.

**Request:**
```json
{
  "language": "Java",
  "errorMessage": "ArrayIndexOutOfBoundsException: Index 3 out of bounds for length 3",
  "code": "int[] numbers = {10, 20, 30}; for (int i = 0; i <= numbers.length; i++) { System.out.println(numbers[i]); }"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "task": "debug",
  "model": "qwen2.5:3b",
  "response": "The loop condition uses i <= numbers.length, which accesses index 3 on an array with valid indices 0 through 2. Change the condition to i < numbers.length.",
  "timestamp": "2026-12-23T20:02:00Z"
}
```

### 4. Code Generator — `POST /api/ai/generate`

`language` is optional.

**Request:**
```json
{
  "language": "Java",
  "prompt": "Write a method that checks whether a given string is a palindrome ignoring case and spaces."
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "task": "generate",
  "model": "qwen2.5:3b",
  "response": "public boolean isPalindrome(String input) {\n    String cleaned = input.replaceAll(\"\\\\s+\", \"\").toLowerCase();\n    String reversed = new StringBuilder(cleaned).reverse().toString();\n    return cleaned.equals(reversed);\n}",
  "timestamp": "2026-12-23T20:03:00Z"
}
```

### 5. Code Reviewer — `POST /api/ai/review`

`language` is optional.

**Request:**
```json
{
  "language": "Java",
  "code": "public int calc(int a, int b) { if (b == 0) return 0; else return a / b; }"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "task": "review",
  "model": "qwen2.5:3b",
  "response": "1. Readability: Rename calc to divide for clarity.\n2. Error handling: Returning 0 on division by zero hides invalid input; consider throwing IllegalArgumentException.\n3. Style: Remove the redundant else after return.",
  "timestamp": "2026-12-23T20:04:00Z"
}
```

### Error Response Example (`400 Bad Request`)

**Request (blank question):**
```json
{
  "question": ""
}
```

**Response:**
```json
{
  "success": false,
  "status": 400,
  "error": "Validation Failed",
  "message": "Question must not be blank",
  "details": {
    "question": "Question must not be blank"
  },
  "timestamp": "2026-12-23T20:05:00Z"
}
```

---

## Postman Testing Instructions

1. Ensure Ollama is running (`ollama serve`) and `qwen2.5:3b` is downloaded (`ollama pull qwen2.5:3b`).
2. Start the Spring Boot app with `./mvnw spring-boot:run`.
3. Open **Postman** and create a new **Collection** named `IntelliAssist AI`.
4. Add five requests to the collection, each configured with:
   - **Method**: `POST`
   - **Header**: `Content-Type: application/json`
   - **Body**: Select **raw** -> **JSON**, and paste one of the example request payloads above.
5. Set the request URLs to:
   - `http://localhost:8080/api/ai/chat`
   - `http://localhost:8080/api/ai/explain`
   - `http://localhost:8080/api/ai/debug`
   - `http://localhost:8080/api/ai/generate`
   - `http://localhost:8080/api/ai/review`
6. Click **Send** and verify that each returns `200 OK` with `"success": true`.
7. To test validation, send `{}` or `{ "question": "" }` to `/api/ai/chat` and verify you receive `400 Bad Request` with `"success": false`.
8. To test Ollama error handling, stop Ollama temporarily and send a valid request to verify you receive `503 Service Unavailable`.

### Quick Test Using `curl`

```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"question":"What is Spring AI?"}'
```

---

## Security Notes

- Submitted and generated code is only passed as text to the local Ollama model and is never compiled or executed.
- Keep local secrets or custom overrides out of version control (`.gitignore` excludes `target/`, IDE files, `.env*`, and local profile files).
