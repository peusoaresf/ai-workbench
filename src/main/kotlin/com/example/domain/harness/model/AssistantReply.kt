package com.example.domain.harness.model

data class AssistantReply(
    val text: String,
    val model: String,
    val finishReason: String?
)
