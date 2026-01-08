package com.laboratorykkoon9.springai.config

import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.memory.MessageWindowChatMemory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SimpleChatConfig {

    // 디버깅 및 모니터링에 유용하며, 기본 로깅 포맷과 커스터마이징 기능을 지원
    // 0 이므로 1을 주면 뒤에 실행 -1 을 주면 먼저실행
    @Bean
    fun simpleLoggerAdvisor() : SimpleLoggerAdvisor = SimpleLoggerAdvisor.builder().build()

    // MessageWindowChatMemory를 사용해 최근 메시지를 유지하는 채팅 메모리
    // 초과 시 오래된 메시지를 순차적으로 제거하며, SystemMessage는 보관하지 않음
    @Bean
    fun chatMemory(): ChatMemory = MessageWindowChatMemory.builder()
            .maxMessages(10) // 최대 보관 메시지 수: 10
            .build()


    // ChatClient 호출 전후에 chatMemory를 이용해 대화 내역을 프롬프트에 자동으로 주입하거나 응답 저장을 수행
    @Bean
    fun messageChatMemoryAdvisor(chatMemory: ChatMemory): MessageChatMemoryAdvisor =
        MessageChatMemoryAdvisor.builder(chatMemory)
            .build()
}