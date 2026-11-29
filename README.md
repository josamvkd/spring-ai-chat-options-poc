# Spring AI Chat Options POC

A Proof of Concept (POC) exploring AI Chat Options using **Spring Boot, Spring AI, and OpenAI**. This project demonstrates how to configure model parameters such as Temperature, Maximum Tokens, Frequency Penalty, Presence Penalty, and Top P, along with synchronous and streaming AI-generated responses.

## Overview

AI Chat Options allow developers to control how a Large Language Model (LLM) generates responses.

Using Spring AI's `ChatClient` and `OpenAiChatOptions`, this POC demonstrates how to customize model behaviour and generate responses using two approaches:

1. **Synchronous Response:** Sends a prompt to OpenAI and retrieves the complete response.
2. **Streaming Response:** Receives the AI-generated response incrementally using reactive streams.

## Key Features

- Integration of OpenAI with Spring Boot using Spring AI.
- OpenAI model configuration using `gpt-4o-mini`.
- Custom Temperature configuration.
- Maximum output token configuration.
- Frequency Penalty and Presence Penalty configuration.
- Top P sampling configuration.
- Synchronous AI response generation.
- Streaming AI responses using `Flux<String>`.
- Reactive response handling using Project Reactor.

## Technology Stack

- Java
- Spring Boot
- Spring AI
- OpenAI API
- Maven
- Project Reactor (`Flux`)
- REST / Spring AI ChatClient

## OpenAI Model Configuration

This POC uses the `gpt-4o-mini` model with the following chat options:

```java
OpenAiChatOptions.builder()
        .model("gpt-4o-mini")
        .temperature(0.5)
        .maxTokens(400)
        .frequencyPenalty(0.7)
        .presencePenalty(0.7)
        .topP(0.5)
        .build();
```

### Understanding AI Chat Options

| Parameter | Configured Value | Description |
|---|---:|---|
| Model | `gpt-4o-mini` | Specifies the OpenAI model used to generate responses. |
| Temperature | `0.5` | Controls response randomness. Lower values generally produce more focused and predictable responses. |
| Max Tokens | `400` | Limits the maximum number of tokens generated in the response. |
| Frequency Penalty | `0.7` | Discourages the model from repeatedly using the same words or phrases. |
| Presence Penalty | `0.7` | Encourages the model to introduce new topics or concepts rather than repeatedly discussing the same ones. |
| Top P | `0.5` | Controls token selection using nucleus sampling, considering tokens within the cumulative probability threshold. |

### 1. Model

The model determines which OpenAI language model processes the prompt.

```java
.model("gpt-4o-mini")
```

This POC uses `gpt-4o-mini` for generating AI responses.

### 2. Temperature

Temperature controls the randomness of the generated response.

```java
.temperature(0.5)
```

- Lower temperature: More focused and predictable responses.
- Higher temperature: More varied and creative responses.

For example:

| Temperature | Expected Behaviour |
|---:|---|
| `0.0` | More deterministic and focused responses. |
| `0.3` | Relatively consistent responses with some variation. |
| `0.5` | Balanced creativity and consistency. |
| `0.8` | More varied and creative responses. |
| `1.0` | Higher response variability. |

### 3. Maximum Tokens

Maximum Tokens controls the maximum number of tokens generated in the response.

```java
.maxTokens(400)
```

For example, setting the maximum to `400` limits the generated output to 400 tokens.

**Important:** Tokens are not the same as words. A token can represent a complete word, part of a word, punctuation, or other text units. The maximum output limit does not determine the exact response length.

### 4. Frequency Penalty

Frequency Penalty discourages the model from repeating words or phrases that have already appeared.

```java
.frequencyPenalty(0.7)
```

A higher frequency penalty generally reduces repetitive wording.

### 5. Presence Penalty

Presence Penalty encourages the model to introduce new topics or concepts.

```java
.presencePenalty(0.7)
```

It is useful when you want the model to explore different ideas rather than repeatedly focusing on the same content.

### 6. Top P

Top P uses nucleus sampling to control the range of tokens considered during response generation.

```java
.topP(0.5)
```

A lower Top P value generally restricts token selection to a smaller group of high-probability candidates.

**Note:** Temperature and Top P both influence response variability. It is generally recommended to experiment with one sampling control at a time rather than changing both simultaneously.

## Implementation: OpenAIChatOptionService

The `OpenAIChatOptionService` class demonstrates two approaches to generating AI responses using Spring AI.

### 1. Synchronous Chat Response

Method: `chatWithOpenAI()`

```java
public String chatWithOpenAI(String message)
{
    return chatClient
            .prompt(message)
            .options(OpenAiChatOptions.builder()
                    .model("gpt-4o-mini")
                    .temperature(0.5)
                    .maxTokens(400)
                    .frequencyPenalty(0.7)
                    .presencePenalty(0.7)
                    .topP(0.5))
            .call()
            .content();
}
```

**How it works:**

1. `.prompt(message)` supplies the user's input.
2. `.options()` configures the OpenAI model and generation parameters.
3. `.model()` selects the `gpt-4o-mini` model.
4. `.temperature()` controls response randomness.
5. `.maxTokens()` limits the generated output.
6. `.frequencyPenalty()` and `.presencePenalty()` influence repetition and topic diversity.
7. `.topP()` configures nucleus sampling.
8. `.call()` executes the request.
9. `.content()` retrieves the complete generated response as a `String`.

**Return Type:** `String`

This approach is suitable when the application needs the complete AI-generated response before returning it to the caller.

### 2. Streaming Chat Response

Method: `chatWithOpenAIStream()`

```java
public Flux<String> chatWithOpenAIStream(String message)
{
    return chatClient
            .prompt(message)
            .stream()
            .content();
}
```

**How it works:**

1. `.prompt(message)` supplies the user's input.
2. `.stream()` enables streaming response generation.
3. `.content()` extracts the generated text incrementally.
4. `Flux<String>` publishes the response as a sequence of text chunks.

**Return Type:** `Flux<String>`

Unlike synchronous execution, streaming does not require the application to wait for the entire response before receiving content.

## Synchronous Response vs Streaming Response

| Feature | Synchronous | Streaming |
|---|---|---|
| Method | `.call()` | `.stream()` |
| Return Type | `String` | `Flux<String>` |
| Response Delivery | Complete response | Incremental chunks |
| User Experience | Waits for the response | Can display content as it arrives |
| Reactive Processing | Not exposed by this method | Supported through Project Reactor |
| Typical Use Case | Backend processing and complete responses | Chat interfaces and real-time response display |

### Example: Synchronous Response

```text
User:
Explain Spring Boot.

AI:
Spring Boot is a Java framework that simplifies
the development of Spring applications...
```

The application receives the complete response after generation finishes.

### Example: Streaming Response

```text
User:
Explain Spring Boot.

AI:
Spring
Spring Boot
Spring Boot is
Spring Boot is a Java
Spring Boot is a Java framework...
```

The response is delivered incrementally, allowing a user interface to display the text as it arrives.

*Illustrative example only; actual chunk boundaries and timing depend on the model and streaming implementation.*

## Understanding Flux<String>

`Flux<String>` is part of Project Reactor and represents a reactive stream that can emit multiple String values over time.

In this POC:

```java
public Flux<String> chatWithOpenAIStream(String message)
```

The method returns a stream of text chunks rather than a single completed String.

This is useful for:
- Building real-time AI chat applications.
- Displaying AI responses progressively.
- Processing response chunks as they arrive.
- Integrating AI streaming with reactive Spring applications.

## Important Implementation Note

The two service methods currently use different option configurations:

- `chatWithOpenAI()` explicitly supplies the model and chat options through `OpenAiChatOptions`.
- `chatWithOpenAIStream()` uses the configured `ChatClient` defaults because it does not explicitly supply the same options.

If you want both methods to use identical model settings, configure the same options for the streaming request as well.

Also, the exact option names and supported parameters can depend on the Spring AI version. Verify compatibility with the version used in your project.

## Configuration

### 1. Configure OpenAI API Key

Set your OpenAI API key as an environment variable:

```bash
export OPENAI_API_KEY=your-openai-api-key
```

### 2. Configure application.yml

Add the following configuration to `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: spring-ai-chat-options-poc
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
```

Ensure the Spring AI OpenAI starter dependency is included in your Maven `pom.xml`, using a version compatible with your Spring Boot and Spring AI setup.

## Getting Started

### Clone the Repository

```bash
git clone <repository-url>
```

### Navigate to the Project

```bash
cd spring-ai-chat-options-poc
```

### Run the Application

Using Maven:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Make sure the OpenAI API key is configured before starting the application.

## Learning Objectives

This POC helps understand:

- How to configure OpenAI chat options using Spring AI.
- How Temperature influences AI-generated responses.
- How Maximum Tokens controls generated output length.
- How Frequency Penalty and Presence Penalty influence response generation.
- How Top P sampling works.
- How to generate synchronous AI responses using `.call()`.
- How to implement streaming AI responses using `.stream()`.
- How to work with reactive `Flux<String>` responses.
- How synchronous and streaming AI interactions differ.

## References

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [Spring AI ChatClient Documentation](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- [Spring AI OpenAI Documentation](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)
- [OpenAI API Documentation](https://platform.openai.com/docs/)
- [Project Reactor Documentation](https://projectreactor.io/docs/core/release/reference/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/index.html)

---

**Note:** This repository is a learning-oriented Proof of Concept focused on understanding AI chat configuration options and streaming responses using Spring Boot, Spring AI, and OpenAI.
