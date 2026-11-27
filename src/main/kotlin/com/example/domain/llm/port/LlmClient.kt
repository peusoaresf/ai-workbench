package com.example.domain.llm.port

import com.example.domain.llm.model.ChatCompletionRequest
import com.example.domain.llm.model.ChatCompletionResponse

interface LlmClient {
    suspend fun complete(request: ChatCompletionRequest): ChatCompletionResponse
}
