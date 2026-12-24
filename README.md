# IntelliAssist AI

**An AI-Powered Software Development Assistant Built with Spring AI and Ollama**

IntelliAssist AI is a Spring Boot REST API application that provides AI-powered assistance for software development tasks. It enables developers to ask programming questions, understand source code, identify and analyze bugs, generate code snippets, and review code quality.

The application integrates **Spring AI** with a locally hosted **Ollama** language model to process user requests and generate context-aware responses through RESTful API endpoints.

## Features

- **AI Developer Chat:** Answer programming and software development questions.
- **Code Explanation:** Explain source code in a clear and understandable way.
- **Bug Analysis:** Analyze source code and error messages to identify potential issues and suggest fixes.
- **Code Generation:** Generate code snippets based on natural-language descriptions.
- **Code Review:** Evaluate code for readability, structure, potential errors, and improvements.
- **Input Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Centralized Exception Handling:** Return consistent error responses for validation failures, malformed requests, unsupported methods, missing endpoints, and AI service connectivity issues.

## Technologies Used

| Technology | Version / Purpose |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.15 |
| Spring AI | 1.1.8 |
| Ollama | Local LLM runtime |
| Qwen | qwen2.5:3b |
| Maven | Maven Wrapper 3.9.16 |
| Spring Web | REST API development |
| Jakarta Validation | Request validation |
| JUnit 5 | Testing |
| Mockito | Mock-based testing |
| SLF4J / Logback | Application logging |
| Postman | API testing |

## Architecture

The application follows a layered architecture that separates HTTP request handling, business logic, data transfer objects, configuration, and exception handling.

### Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com/
    │       └── intelliassist/
    │           └── ai/
    │               ├── IntelliAssistAiApplication.java
    │               ├── config/
    │               │   └── AiClientConfig.java
    │               ├── controller/
    │               │   └── AiAssistantController.java
    │               ├── dto/
    │               │   ├── AiResponse.java
    │               │   ├── ChatRequest.java
    │               │   ├── CodeRequest.java
    │               │   ├── DebugRequest.java
    │               │   ├── ErrorResponse.java
    │               │   └── GenerateRequest.java
    │               ├── exception/
    │               │   ├── AiServiceException.java
    │               │   └── GlobalExceptionHandler.java
    │               └── service/
    │                   └── AiAssistantService.java
    └── resources/
        └── application.properties
```

### Layer Responsibilities

1. **Controller:** Exposes the REST API endpoints under `/api/ai`, receives incoming requests, validates request bodies, and returns appropriate HTTP responses.
2. **Service:** Uses Spring AI's `ChatClient` to communicate with the Ollama language model and process task-specific prompts.
3. **DTO:** Defines request and response structures using Java records, including validation constraints.
4. **Configuration:** Configures the AI client and its dependencies.
5. **Exception Handling:** Uses `@RestControllerAdvice` to handle application exceptions and return structured error responses.

## Prerequisites

Before running the application, ensure the following are installed:

- Java Development Kit (JDK) 17.
- Ollama.
- Git (if cloning the repository).
- Postman or curl for API testing.

Maven does not need to be installed globally because the project includes the Maven Wrapper.

Verify your Java installation:

```bash
java -version
```

## Installation and Setup

### 1. Clone the Repository
https://github.com/AAU-CTBE-SiTE/EAD-eden-yirefu-ugr-2749-16

### 2. Install Ollama

Download and install Ollama:

[https://ollama.com/download](https://ollama.com/download)

For Linux, use:

```bash
curl -fsSL https://ollama.com/install.sh | sh
```

### 3. Download the Language Model

Pull the default model:

```bash
ollama pull qwen2.5:3b
```

Verify that the model is available:

```bash
ollama list
```

Ollama normally runs as a background service. If it is not running, start it with:

```bash
ollama serve
```

The default Ollama API address is:

```text
http://localhost:11434
```

### 4. Application Configuration

The default configuration is defined in:

`src/main/resources/application.properties`

```properties
spring.application.name=IntelliAssistAI
server.port=8080

spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen2.5:3b
spring.ai.ollama.chat.options.temperature=0.3
spring.ai.ollama.init.pull-model-strategy=never

logging.level.root=INFO
logging.level.com.intelliassist.ai=INFO
```

To use another locally available Ollama model, update the model property and ensure that the model has been downloaded.

For example:

```properties
spring.ai.ollama.chat.options.model=llama3.2:3b
```

## Running the Application

Run the following commands from the project root directory.

### Windows (PowerShell / Command Prompt)

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Run the tests:

```powershell
.\mvnw.cmd clean verify
```

Build the application:

```powershell
.\mvnw.cmd clean package
```

### macOS / Linux

Start the application:

```bash
./mvnw spring-boot:run
```

Run the tests:

```bash
./mvnw clean verify
```

Build the application:

```bash
./mvnw clean package
```

### Run the Packaged JAR

After successfully building the project:

```bash
java -jar target/intelliassist-ai-1.0.0.jar
```

The application will start on:

`http://localhost:8080`

## REST API Documentation

All endpoints use HTTP POST and accept JSON request bodies.

Base URL:

```text
http://localhost:8080/api/ai
```

### Available Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/chat` | Answer software development questions. |
| POST | `/explain` | Explain source code. |
| POST | `/debug` | Analyze code and identify potential bugs. |
| POST | `/generate` | Generate code from natural-language descriptions. |
| POST | `/review` | Review code quality and suggest improvements. |

All successful responses follow a consistent response structure containing the success status, task name, model name, generated response, and timestamp.

### 1. AI Developer Chat

**Endpoint:** `POST /api/ai/chat`

Ask programming and software development questions.

Request:

```json
{
  "question": "What is the difference between a List and a Set in Java?"
}
```

Example response:

```json
{
  "success": true,
  "task": "chat",
  "model": "qwen2.5:3b",
  "response": "A List allows duplicate elements and preserves insertion order, while a Set stores only unique elements.",
  "timestamp": "2026-12-23T20:00:00Z"
}
```

### 2. Code Explanation

**Endpoint:** `POST /api/ai/explain`

Explain source code in a selected programming language.

Request:

```json
{
  "language": "Java",
  "code": "public int factorial(int n) { return (n <= 1) ? 1 : n * factorial(n - 1); }"
}
```

The `language` field is optional.

### 3. Bug Analysis

**Endpoint:** `POST /api/ai/debug`

Analyze source code and optionally provide an error message to help identify bugs.

Request:

```json
{
  "language": "Java",
  "errorMessage": "ArrayIndexOutOfBoundsException: Index 3 out of bounds for length 3",
  "code": "int[] numbers = {10, 20, 30}; for (int i = 0; i <= numbers.length; i++) { System.out.println(numbers[i]); }"
}
```

The `language` and `errorMessage` fields are optional.

### 4. Code Generation

**Endpoint:** `POST /api/ai/generate`

Generate source code based on a natural-language description.

Request:

```json
{
  "language": "Java",
  "prompt": "Write a method that checks whether a given string is a palindrome ignoring case and spaces."
}
```

The `language` field is optional.

### 5. Code Review

**Endpoint:** `POST /api/ai/review`

Review source code and provide recommendations for improving its quality.

Request:

```json
{
  "language": "Java",
  "code": "public int calc(int a, int b) { if (b == 0) return 0; else return a / b; }"
}
```

The `language` field is optional.

## Error Handling

The application provides centralized exception handling through `GlobalExceptionHandler`.

It handles:

- Request validation failures.
- Malformed JSON payloads.
- Unsupported HTTP methods.
- Missing API endpoints.
- AI service connectivity failures.

Example validation error response:

**HTTP Status:** `400 Bad Request`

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

When Ollama is unavailable, the application handles the AI service connectivity failure and returns an appropriate service-unavailable response.

## Testing

The project uses JUnit 5 and Mockito to test application behavior and service logic.

Run the complete test suite:

**Windows:**

```powershell
.\mvnw.cmd clean verify
```

**macOS / Linux:**

```bash
./mvnw clean verify
```

Postman can also be used to test the REST API endpoints manually.

### Postman Testing

1. Ensure Ollama is running.
2. Confirm that `qwen2.5:3b` is available.
3. Start the Spring Boot application.
4. Open Postman.
5. Create a collection named `IntelliAssist AI`.
6. Add the five POST requests listed in the API documentation.
7. Set the `Content-Type` header to `application/json`.
8. Select **Body → raw → JSON** and provide the relevant request payload.
9. Send each request and verify the response.

Example endpoint:

```text
POST http://localhost:8080/api/ai/chat
```

Example request:

```json
{
  "question": "What is Spring AI?"
}
```

You can also test validation by sending an empty request body or a blank question.

To test AI service error handling, temporarily stop Ollama and send a valid request.

## Project Goals

IntelliAssist AI demonstrates the integration of modern Java backend technologies with locally hosted large language models. It applies REST API development, layered architecture, request validation, centralized exception handling, and automated testing to an AI-powered software development application.

---

**Built with Java, Spring Boot, Spring AI, and Ollama.**
