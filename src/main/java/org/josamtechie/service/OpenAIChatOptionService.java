package org.josamtechie.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class OpenAIChatOptionService
{

    private final ChatClient chatClient;

    public OpenAIChatOptionService(ChatClient chatClient)
    {
        this.chatClient = chatClient;
    }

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

    public Flux<String> chatWithOpenAIStream(String message)
    {
        return chatClient
                .prompt(message)
                .stream()
                .content();
    }
}
