package com.laboratorykkoon9.springai

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux

@RestController
internal class SimpleChatController(chatClientBuilder: ChatClient.Builder) {
    private val chatClient = chatClientBuilder.build()

    @GetMapping("/ai")
    fun generation(userPrompt: String): String? {
        return chatClient.prompt()
            .user(userPrompt)
            .call()
            .content()
    }

    @GetMapping(value = ["/call"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun call(userPrompt: String): ChatResponse? {
        return chatClient.prompt()
            .user(userPrompt)
            .call().chatResponse()
    }

    @GetMapping(value = ["/stream"], produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(userPrompt: String): Flux<String> {
        return chatClient.prompt()
            .user(userPrompt)
            .stream()
            .content()
    }
}