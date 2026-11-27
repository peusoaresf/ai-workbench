package com.example.domain.llm.model

data class ChatCompletionResponse(
    val model: String,
    val message: ChatMessage,
    val finishReason: String?
)
