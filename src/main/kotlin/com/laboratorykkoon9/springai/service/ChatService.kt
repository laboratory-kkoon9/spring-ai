package com.laboratorykkoon9.springai.service

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.ChatClient.AdvisorSpec
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec
import org.springframework.ai.chat.client.advisor.api.Advisor
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux


@Service
class ChatService(
    chatClientBuilder: ChatClient.Builder,
    advisors: List<Advisor>
) {
    private val chatClient: ChatClient = chatClientBuilder.defaultAdvisors(advisors).build()

    private fun buildChatClientRequestSpec(conversationId: String, prompt: Prompt): ChatClientRequestSpec {
        return chatClient.prompt(prompt)
            .advisors { advisors: AdvisorSpec -> advisors.param(ChatMemory.CONVERSATION_ID, conversationId) }
    }

    fun stream(conversationId: String, prompt: Prompt): Flux<String> {
        return buildChatClientRequestSpec(conversationId, prompt).stream().content()
    }

    fun call(conversationId: String, prompt: Prompt): ChatResponse? {
        return buildChatClientRequestSpec(conversationId, prompt).call().chatResponse()
    }

    enum class Emotion {
        VERY_NEGATIVE, NEGATIVE, NEUTRAL, POSITIVE, VERY_POSITIVE
    }

    data class EmotionEvaluation(val emotion: Emotion, val reason: List<String>)

    fun callEmotionEvaluation(conversationId: String, prompt: Prompt): EmotionEvaluation? =
        buildChatClientRequestSpec(conversationId, prompt)
            .call()
            .entity(EmotionEvaluation::class.java)

}