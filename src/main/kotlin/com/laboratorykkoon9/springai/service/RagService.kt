package com.laboratorykkoon9.springai.service

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.ChatClient.AdvisorSpec
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec
import org.springframework.ai.chat.client.advisor.api.Advisor
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.prompt.ChatOptions
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux


@Service
class RagChatService(chatClientBuilder: ChatClient.Builder, advisors: List<Advisor>) {
    // RAG 에서는 검색된 내용을 기반으로 정확한 정보를 생성해야 하므로 생성 다양성을 줄이기 위해 temperature를 0.0으로 설정
    private val chatClient: ChatClient =
        chatClientBuilder.defaultOptions(ChatOptions.builder().temperature(0.0).build())
            .defaultAdvisors(advisors).build()

    private fun buildChatClientRequestSpec(
        conversationId: String,
        prompt: Prompt,
        filterExpressionAsOpt: String?
    ): ChatClientRequestSpec {
        val chatClientRequestSpec = chatClient.prompt(prompt)
            .advisors { advisors: AdvisorSpec -> advisors.param(ChatMemory.CONVERSATION_ID, conversationId) }

        // filterExpression 이 있을 경우 VectorStore 검색 필터 설정
        filterExpressionAsOpt?.let {
            chatClientRequestSpec.advisors { advisors: AdvisorSpec ->
                advisors.param(
                    VectorStoreDocumentRetriever.FILTER_EXPRESSION,
                    it
                )
            }
        }
        return chatClientRequestSpec
    }

    fun stream(conversationId: String, prompt: Prompt, filterExpressionAsOpt: String?): Flux<String> {
        return buildChatClientRequestSpec(conversationId, prompt, filterExpressionAsOpt).stream().content()
    }

    fun call(conversationId: String, prompt: Prompt, filterExpressionAsOpt: String?): ChatResponse? {
        return buildChatClientRequestSpec(conversationId, prompt, filterExpressionAsOpt).call().chatResponse()
    }
}