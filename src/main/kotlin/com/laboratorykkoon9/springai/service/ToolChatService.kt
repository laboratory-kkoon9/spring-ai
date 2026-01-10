package com.laboratorykkoon9.springai.service

import com.laboratorykkoon9.springai.tool.Tools
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.ChatClient.AdvisorSpec
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec
import org.springframework.ai.chat.client.advisor.api.Advisor
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.ai.model.tool.ToolCallingChatOptions
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux


@Service
class ToolChatService(
    private val chatClientBuilder: ChatClient.Builder,
    private val advisors: List<Advisor>,
    @Value("\${app.chat.default-system-prompt:}") systemPrompt: String,
    tools: Tools
) {
    // Tool 에서 제공한 내용을 기반으로 정보를 생성 해야 하므로 temperature를 0.2 로 설정
    private val chatClient: ChatClient = chatClientBuilder.defaultSystem(systemPrompt)
        .defaultTools(tools)
        .defaultOptions(
            ToolCallingChatOptions.builder()
                .internalToolExecutionEnabled(true) // 생략해도 true가 기본값
                .temperature(0.2)
                .build()
        ).defaultAdvisors(advisors).build()

    private fun buildChatClientRequestSpec(conversationId: String, prompt: Prompt): ChatClientRequestSpec {
        return chatClient.prompt(prompt)
            .advisors({ advisors: AdvisorSpec -> advisors.param(ChatMemory.CONVERSATION_ID, conversationId) })
    }

    fun stream(conversationId: String, prompt: Prompt): Flux<String> {
        return buildChatClientRequestSpec(conversationId, prompt).stream().content()
    }

    fun call(conversationId: String, prompt: Prompt): ChatResponse? {
        return buildChatClientRequestSpec(conversationId, prompt).call().chatResponse()
    }
}