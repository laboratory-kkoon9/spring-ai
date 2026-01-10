package com.laboratorykkoon9.springai.tool

import org.springframework.ai.model.tool.ToolCallingManager
import org.springframework.ai.tool.execution.DefaultToolExecutionExceptionProcessor
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ToolConfig {
    @Bean
    fun toolCallingManager(): ToolCallingManager {
        return ToolCallingManager.builder().build()
    }

    @Bean
    fun toolExecutionExceptionProcessor(): ToolExecutionExceptionProcessor {
        // alwaysThrow를 true로 설정: 예외를 상위(chatClient 사용 Service)로 던짐
        // false(기본값): 예외를 AI 모델에 메시지로 전달
        return DefaultToolExecutionExceptionProcessor(false)
    }
}