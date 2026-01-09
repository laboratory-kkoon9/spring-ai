package com.laboratorykkoon9.springai.rest

import com.laboratorykkoon9.springai.service.RagChatService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import jakarta.annotation.Nullable
import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import org.springframework.ai.chat.messages.Message
import org.springframework.ai.chat.messages.SystemMessage
import org.springframework.ai.chat.messages.UserMessage
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.prompt.DefaultChatOptions
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux


@RestController
@RequestMapping("/rag")
internal class RagChatController(
    private val ragChatService: RagChatService
) {

    data class RagPromptBody(
        @field:Schema(description = "대화 식별자", example = "conv-1234")
        @field:NotEmpty
        @param:NotEmpty
        @param:Schema(
            description = "대화 식별자",
            example = "conv-1234"
        ) val conversationId: String,

        @field:Schema(
            description = "사용자 입력 프롬프트",
            example = "안녕하세요, 오늘 날씨 어때요?"
        )
        @field:NotEmpty
        @param:NotEmpty
        @param:Schema(
            description = "사용자 입력 프롬프트",
            example = "안녕하세요, 오늘 날씨 어때요?"
        ) val userPrompt: String,

        @field:Schema(
            description = "시스템 프롬프트(선택)",
            example = "You are a helpful assistant."
        )
        @field:Nullable
        @param:Nullable
        @param:Schema(
            description = "시스템 프롬프트(선택)",
            example = "You are a helpful assistant."
        ) val systemPrompt: String?,

        @field:Schema(
            description = "채팅 옵션(선택)",
            implementation = DefaultChatOptions::class
        )
        @field:Nullable
        @param:Nullable
        @param:Schema(
            description = "채팅 옵션(선택)",
            implementation = DefaultChatOptions::class
        ) val chatOptions: DefaultChatOptions?,

        @field:Schema(
            description = "VectorStore FilterExpression",
            example = "source == 'document1.pdf'"
        )
        @field:Nullable
        @param:Nullable
        @param:Schema(
            description = "VectorStore FilterExpression",
            example = "source == 'document1.pdf'"
        ) val filterExpression: String?
    )

    @Operation(
        summary = "단일 응답 채팅",
        requestBody = RequestBody(
            required = true,
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = RagPromptBody::class),
                    examples = [
                        ExampleObject(
                            name = "예시",
                            value = """
                        {
                          "conversationId": "conv-1234",
                          "userPrompt": "안녕하세요, 오늘 날씨 어때요?",
                          "systemPrompt": null,
                          "chatOptions": null,
                          "filterExpression": null
                        }
                        """
                        )
                    ]
                )
            ]
        )
    )
    @PostMapping(value = ["/call"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun call(@RequestBody @Valid ragPromptBody: RagPromptBody): ChatResponse? {
        val promptBuilder = getPromptBuilder(ragPromptBody)
        return ragChatService.call(
            conversationId = ragPromptBody.conversationId,
            prompt = promptBuilder.build(),
            filterExpressionAsOpt = ragPromptBody.filterExpression,
        )
    }

    @Operation(
        summary = "채팅 스트리밍 응답 (SSE)", description = "PromptBody를 받아 이벤트 스트림으로 응답을 반환합니다.",
        requestBody = RequestBody(
            required = true,
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = RagPromptBody::class),
                    examples = [
                        ExampleObject(
                            name = "스트림 예시",
                            summary = "Streaming chat 예시",
                            value = """
                        {
                      "conversationId": "conv-5678",
                      "userPrompt": "안녕하세요, 뉴스 알려줘",
                      "systemPrompt": null,
                      "chatOptions": {
                        "maxTokens": 100,
                        "temperature": 0.7
                        }
                        """
                        )
                    ]
                )
            ]
        )
    )
    @PostMapping(value = ["/stream"], produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(@RequestBody @Valid ragPromptBody: RagPromptBody): Flux<String> {
        val promptBuilder = getPromptBuilder(ragPromptBody)
        return ragChatService.stream(
            conversationId = ragPromptBody.conversationId,
            prompt = promptBuilder.build(),
            filterExpressionAsOpt = ragPromptBody.filterExpression,
        )
    }

    companion object {
        private fun getPromptBuilder(ragPromptBody: RagPromptBody): Prompt.Builder {
            val messages = mutableListOf<Message>()
            ragPromptBody.systemPrompt?.let {
                messages.add(SystemMessage.builder().text(it).build())
            }

            messages.add(UserMessage.builder().text(ragPromptBody.userPrompt).build())

            val promptBuilder = Prompt.builder().messages(messages)

            ragPromptBody.chatOptions?.let {
                promptBuilder.chatOptions(it)
            }


            return promptBuilder
        }
    }
}