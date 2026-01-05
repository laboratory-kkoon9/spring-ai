package com.laboratorykkoon9.springai.rest

import com.laboratorykkoon9.springai.service.ChatService
import com.laboratorykkoon9.springai.service.ChatService.EmotionEvaluation
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody as SwaggerRequestBody
import org.springframework.web.bind.annotation.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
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
@RequestMapping("/chat")
internal class ChatController(private val chatService: ChatService) {
    @JvmRecord
    data class PromptBody(
        @field:Schema(description = "대화 식별자", example = "conv-1234") @field:NotEmpty @param:NotEmpty @param:Schema(
            description = "대화 식별자",
            example = "conv-1234"
        ) val conversationId: String,
        @field:Schema(
            description = "사용자 입력 프롬프트",
            example = "안녕하세요, 오늘 날씨 어때요?"
        ) @field:NotEmpty @param:NotEmpty @param:Schema(
            description = "사용자 입력 프롬프트",
            example = "안녕하세요, 오늘 날씨 어때요?"
        ) val userPrompt: String,
        @field:Schema(
            description = "시스템 프롬프트(선택)",
            example = "You are a helpful assistant."
        ) @field:Nullable @param:Nullable @param:Schema(
            description = "시스템 프롬프트(선택)",
            example = "You are a helpful assistant."
        ) val systemPrompt: String?,
        @field:Schema(
            description = "채팅 옵션(선택)",
            implementation = DefaultChatOptions::class
        ) @field:Nullable @param:Nullable @param:Schema(
            description = "채팅 옵션(선택)",
            implementation = DefaultChatOptions::class
        ) val chatOptions: DefaultChatOptions?
    )

    @Operation(
        summary = "단일 응답 채팅",
        description = "PromptBody를 받아 콜백으로 응답을 반환합니다.",
        requestBody = SwaggerRequestBody(
            required = true,
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = PromptBody::class),
                    examples = [
                        ExampleObject(
                            name = "예시",
                            value = """
                        {
                          "conversationId": "conv-1234",
                          "userPrompt": "안녕하세요, 오늘 날씨 어때요?",
                          "systemPrompt": null,
                          "chatOptions": null
                        }
                        """
                        )
                    ]
                )
            ]
        )
    )
    @PostMapping(value = ["/call"], produces = [MediaType.APPLICATION_JSON_VALUE])
    private fun call(@RequestBody @Valid promptBody: PromptBody): ChatResponse? {
        val promptBuilder = getPromptBuilder(promptBody)
        return chatService.call(promptBody.conversationId, promptBuilder.build())
    }

    @Operation(
        summary = "채팅 스트리밍 응답 (SSE)",
        description = "PromptBody를 받아 이벤트 스트림으로 응답을 반환합니다.",
        requestBody = SwaggerRequestBody(
            required = true,
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = PromptBody::class),
                    examples = [
                        ExampleObject(
                            name = "스트림 예시",
                            summary = "Streaming chat 예시",
                            value = """{"conversationId":"conv-5678","userPrompt":"안녕하세요, 뉴스 알려줘","systemPrompt":null,"chatOptions":{"maxTokens":100,"temperature":0.7}}"""
                        )
                    ]
                )
            ]
        )
    )
    @PostMapping(value = ["/stream"], produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(@RequestBody @Valid promptBody: PromptBody): Flux<String> {
        val promptBuilder = getPromptBuilder(promptBody)
        return chatService.stream(promptBody.conversationId, promptBuilder.build())
    }

    @Operation(
        summary = "감정 평가 응답",
        description = "입력된 prompt에 대해 감정 평가를 수행하고 결과를 반환합니다.",
        requestBody = SwaggerRequestBody( // 1. 별칭 사용
            required = true,
            content = [ // 2. 배열 형식 [] 적용
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = PromptBody::class),
                    examples = [ // 3. 예시도 배열 형식
                        ExampleObject(
                            name = "감정 평가 요청 예시",
                            value = """{
                          "conversationId": "conv-xyz",
                          "userPrompt": "이 제품 정말 좋네요!"
                        }"""
                        )
                    ]
                )
            ]
        )
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "감정 평가 결과 반환",
                content = [ // 4. 응답부 Content도 배열 형식
                    Content(
                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = Schema(implementation = EmotionEvaluation::class),
                        examples = [
                            ExampleObject(
                                name = "응답 예시",
                                value = """{
                              "label": "POSITIVE",
                              "reason": [
                                "“정말 최고” → 매우 긍정적 표현.",
                                "“편해졌어요” → 실생활에 긍정적 영향."
                              ]
                            }"""
                            )
                        ]
                    )
                ]
            )
        ]
    )
    @PostMapping(value = ["/emotion"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun callEmotionEvaluation(@RequestBody @Valid promptBody: PromptBody): EmotionEvaluation? {
        val promptBuilder = getPromptBuilder(promptBody)
        return chatService.callEmotionEvaluation(promptBody.conversationId, promptBuilder.build())
    }

    companion object {
        private fun getPromptBuilder(promptBody: PromptBody): Prompt.Builder {
            val messages = mutableListOf<Message>()

            promptBody.systemPrompt?.takeIf { it.isNotBlank() }?.let {
                messages.add(SystemMessage.builder().text(it).build())
            }

            messages.add(UserMessage.builder().text(promptBody.userPrompt).build())

            val promptBuilder = Prompt.builder().messages(messages)

            promptBody.chatOptions?.let {
                promptBuilder.chatOptions(it)
            }

            return promptBuilder
        }
    }
}