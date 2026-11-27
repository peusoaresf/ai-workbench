package com.example.fakes

import com.example.domain.llm.models.ChatCompletionRequest
import com.example.domain.llm.models.ChatCompletionResponse
import com.example.domain.llm.ports.LlmClient

// TODO: still unsure where to place the fakes but... placing in its domain feels wrong since it's an
// implementation of a port, not exactly a service directly provided by any domain... if anything it should go
// in the adapter folder, but then we gotta place tests for those there... might as well bundle every fake together?

class FakeLlmClient(
    private val response: ChatCompletionResponse
) : LlmClient {

    val receivedRequests = mutableListOf<ChatCompletionRequest>()

    override suspend fun complete(request: ChatCompletionRequest): ChatCompletionResponse {
        receivedRequests += request
        return response
    }
}
