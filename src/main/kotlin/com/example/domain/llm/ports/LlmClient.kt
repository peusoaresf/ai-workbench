package com.example.domain.llm.ports

import com.example.domain.llm.models.ChatCompletionRequest
import com.example.domain.llm.models.ChatCompletionResponse

interface LlmClient {
    suspend fun complete(request: ChatCompletionRequest): ChatCompletionResponse
}
