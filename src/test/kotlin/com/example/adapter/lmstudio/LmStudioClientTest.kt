package com.example.adapter.lmstudio

import com.example.domain.llm.models.ChatCompletionRequest
import com.example.domain.llm.models.ChatCompletionResponse
import com.example.domain.llm.models.ChatMessage
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json

class LmStudioClientTest : BehaviorSpec({

    Given("an LM Studio-compatible model endpoint") {
        When("a chat completion is requested") {
            Then("the adapter returns the assistant message") {
                runTest {
                    val httpClient = mockHttpClient(
                        responseBody = """
                            {
                              "id": "completion-test",
                              "object": "chat.completion",
                              "created": 1700000000,
                              "model": "local-model",
                              "choices": [
                                {
                                  "index": 0,
                                  "message": {
                                    "role": "assistant",
                                    "content": "Hello from the local model"
                                  },
                                  "finish_reason": "stop"
                                }
                              ]
                            }
                        """.trimIndent()
                    )

                    val client = LmStudioClient(
                        httpClient = httpClient,
                        baseUrl = "http://localhost:1234/v1"
                    )

                    val result: ChatCompletionResponse = client.complete(
                        ChatCompletionRequest(
                            model = "local-model",
                            messages = listOf(
                                ChatMessage(
                                    role = "user",
                                    content = "Say hello"
                                )
                            )
                        )
                    )

                    result.model shouldBe "local-model"
                    result.message shouldBe ChatMessage(
                        role = "assistant",
                        content = "Hello from the local model"
                    )
                    result.finishReason shouldBe "stop"
                }
            }
        }
    }

    Given("LM Studio returns no completion choices") {
        When("a completion is requested") {
            Then("the adapter reports a useful error") {
                runTest {
                    val httpClient = mockHttpClient(
                        responseBody = """
                            {
                              "model": "local-model",
                              "choices": []
                            }
                        """.trimIndent()
                        )

                    val client = LmStudioClient(
                        httpClient = httpClient,
                        baseUrl = "http://localhost:1234/v1"
                    )

                    val result = runCatching {
                        client.complete(
                            ChatCompletionRequest(
                                model = "local-model",
                                messages = listOf(ChatMessage("user", "Hello"))
                            )
                        )
                    }

                    result.isFailure shouldBe true
                    result.exceptionOrNull()?.message shouldBe "LM Studio returned no completion choices"
                }
            }
        }
    }
})

private fun mockHttpClient(responseBody: String): HttpClient {
    val engine = MockEngine.create {
        addHandler {
            respond(
                content = responseBody,
                status = HttpStatusCode.OK,
                headers = headersOf(
                    "Content-Type" to listOf(ContentType.Application.Json.toString())
                )
            )
        }
    }

    return HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }
}
