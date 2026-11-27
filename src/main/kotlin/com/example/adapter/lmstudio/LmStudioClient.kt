package com.example.adapter.lmstudio

import com.example.domain.llm.models.ChatCompletionRequest
import com.example.domain.llm.models.ChatCompletionResponse
import com.example.domain.llm.models.ChatMessage
import com.example.domain.llm.ports.LlmClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class LmStudioClient(
    private val httpClient: HttpClient,
    private val baseUrl: String
) : LlmClient {
    override suspend fun complete(request: ChatCompletionRequest): ChatCompletionResponse {
        val response: LmStudioChatCompletionResponse = httpClient.post("$baseUrl/chat/completions") {
            contentType(ContentType.Application.Json)
            setBody(request.toWireRequest())
        }.body()

        val choice = response.choices.firstOrNull()
            ?: error("LM Studio returned no completion choices")

        return ChatCompletionResponse(
            model = response.model,
            message = ChatMessage(
                role = choice.message.role,
                content = choice.message.content
            ),
            finishReason = choice.finishReason
        )
    }

    private fun ChatCompletionRequest.toWireRequest() =
        LmStudioChatCompletionRequest(
            model = model,
            messages = messages.map {
                LmStudioMessage(
                    role = it.role,
                    content = it.content
                )
            },
            temperature = temperature
        )
}

@Serializable
private data class LmStudioChatCompletionRequest(
    val model: String,
    val messages: List<LmStudioMessage>,
    val temperature: Double
)

@Serializable
private data class LmStudioChatCompletionResponse(
    val model: String,
    val choices: List<LmStudioChoice>
)

@Serializable
private data class LmStudioChoice(
    val message: LmStudioMessage,
    @SerialName("finish_reason")
    val finishReason: String? = null
)

@Serializable
private data class LmStudioMessage(
    val role: String,
    val content: String
)
