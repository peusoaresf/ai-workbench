package com.example.domain.harness

import com.example.domain.harness.model.AssistantReply
import com.example.domain.harness.model.UserPrompt
import com.example.domain.llm.model.ChatCompletionRequest
import com.example.domain.llm.model.ChatMessage
import com.example.domain.llm.port.LlmClient

class ChatHarness(
    private val llmClient: LlmClient,
    private val model: String,
    private val systemInstruction: String? = null,
) {
    suspend fun respond(prompt: UserPrompt): AssistantReply {
        if (prompt.text.isBlank()) {
            throw IllegalArgumentException("User prompt must not be blank")
        }

        val completion = llmClient.complete(
            ChatCompletionRequest(
                model = model,
                temperature = 0.0,
                messages = getMessages(prompt),
            )
        )

        return AssistantReply(
            text = completion.message.content,
            model = completion.model,
            finishReason = completion.finishReason,
        )
    }

    private fun getMessages(prompt: UserPrompt) : List<ChatMessage> {
        val userMessage = ChatMessage(role = "user", content = prompt.text)

        if (systemInstruction.isNullOrBlank()) {
            return listOf(userMessage)
        }

        return listOf(
            ChatMessage(role = "system", content = systemInstruction),
            userMessage
        )
    }
}

