package com.example.domain.harness

import com.example.domain.harness.model.AssistantReply
import com.example.domain.harness.model.UserPrompt
import com.example.domain.llm.model.ChatCompletionResponse
import com.example.domain.llm.model.ChatMessage
import com.example.fakes.FakeLlmClient
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest

class ChatHarnessTest : BehaviorSpec({

    Given("a model that returns an assistant answer") {
        When("the harness receives a user prompt") {
            Then("it returns the assistant answer") {
                runTest {
                    val fakeClient = FakeLlmClient(
                        response = ChatCompletionResponse(
                            model = "fake-model",
                            message = ChatMessage(
                                role = "assistant",
                                content = "The answer"
                            ),
                            finishReason = "stop"
                        ),
                    )

                    val harness = ChatHarness(
                        llmClient = fakeClient,
                        model = "fake-model"
                    )

                    val result = harness.respond(
                        UserPrompt("What is an LLM?")
                    )

                    result shouldBe AssistantReply(
                        text = "The answer",
                        model = "fake-model",
                        finishReason = "stop"
                    )
                }
            }
        }
    }

    Given("a harness with a system instruction") {
        When("the harness receives a user prompt") {
            Then("it sends the system and user messages to the model") {
                runTest {
                    val fakeLlm = FakeLlmClient(
                        response = ChatCompletionResponse(
                            model = "fake-model",
                            message = ChatMessage("assistant", "Okay"),
                            finishReason = "stop"
                        )
                    )

                    val harness = ChatHarness(
                        llmClient = fakeLlm,
                        model = "fake-model",
                        systemInstruction = "Answer concisely."
                    )

                    harness.respond(UserPrompt("Explain RAG."))

                    fakeLlm.receivedRequests shouldHaveSize 1

                    val request = fakeLlm.receivedRequests.single()
                    request.model shouldBe "fake-model"
                    request.temperature shouldBe 0.0
                    request.messages shouldBe listOf(
                        ChatMessage("system", "Answer concisely."),
                        ChatMessage("user", "Explain RAG.")
                    )
                }
            }
        }
    }

    Given("a harness without a system instruction") {
        When("the harness receives a user prompt") {
            Then("it sends only the user message") {
                runTest {
                    val fakeLlm = FakeLlmClient(
                        response = ChatCompletionResponse(
                            model = "fake-model",
                            message = ChatMessage("assistant", "Okay"),
                            finishReason = "stop"
                        )
                    )

                    val harness = ChatHarness(
                        llmClient = fakeLlm,
                        model = "fake-model"
                    )

                    harness.respond(UserPrompt("Hello"))

                    fakeLlm.receivedRequests.single().messages shouldBe listOf(
                        ChatMessage("user", "Hello")
                    )
                }
            }
        }
    }

    Given("a blank system instruction") {
        When("the harness receives a user prompt") {
            Then("it does not send an empty system message") {
                runTest {
                    val fakeLlm = FakeLlmClient(
                        response = ChatCompletionResponse(
                            model = "fake-model",
                            message = ChatMessage("assistant", "Okay"),
                            finishReason = "stop"
                        )
                    )

                    val harness = ChatHarness(
                        llmClient = fakeLlm,
                        model = "fake-model",
                        systemInstruction = "   "
                    )

                    harness.respond(UserPrompt("Hello"))

                    fakeLlm.receivedRequests.single().messages shouldBe listOf(
                        ChatMessage("user", "Hello")
                    )
                }
            }
        }
    }

    Given("a blank user prompt") {
        When("the harness tries to respond") {
            Then("it fails without calling the model") {
                runTest {
                    val fakeLlm = FakeLlmClient(
                        response = ChatCompletionResponse(
                            model = "fake-model",
                            message = ChatMessage("assistant", "Should not be used"),
                            finishReason = "stop"
                        )
                    )

                    val harness = ChatHarness(
                        llmClient = fakeLlm,
                        model = "fake-model"
                    )

                    val result = runCatching {
                        harness.respond(UserPrompt("   "))
                    }

                    result.isFailure shouldBe true
                    result.exceptionOrNull()?.message shouldBe
                        "User prompt must not be blank"
                    fakeLlm.receivedRequests shouldHaveSize 0
                }
            }
        }
    }

})
