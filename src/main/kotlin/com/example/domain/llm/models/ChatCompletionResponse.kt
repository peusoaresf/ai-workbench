package com.example.domain.llm.models

data class ChatCompletionResponse(
    val model: String,
    val message: ChatMessage,
    val finishReason: String?
)
