package org.josamtechie.controller;

import org.josamtechie.service.OpenAIChatOptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chat-options")
public class OpenAIChatOptionController
{

    @Autowired
    private OpenAIChatOptionService service;

    @GetMapping("/chat")
    public String chatWithOpenAI(@RequestParam String message)
    {
        return service.chatWithOpenAI(message);
    }

    @GetMapping("/chat-stream")
    public Flux<String> chatWithOpenAIStream(@RequestParam String message)
    {
        return service.chatWithOpenAIStream(message);
    }

    @GetMapping(value = "/chat-stream-ui-response", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatWithOpenAIStreamUIResponse(@RequestParam String message)
    {
        return service.chatWithOpenAIStream(message);
    }
}
