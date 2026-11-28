package com.example.domain.harness

import com.example.domain.harness.model.AssistantReply
import com.example.domain.harness.model.UserPrompt
import com.example.domain.llm.model.ChatCompletionRequest
import com.example.fakes.FakeLlmClient
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ChatHarnessTest : BehaviorSpec({

    Given("a harness with a system instruction") {

        val (harness, scenario) = ChatHarnessScenario.Builder()
            .withModel("fake-model")
            .withReply("The reply")
            .withFinishReasonStop()
            .withSystemInstruction("Answer concisely.")
            .build()

        When("the harness receives a user prompt") {

            val result = harness.respond(UserPrompt("Explain RAG."))

            Then("it returns the model reply") {
                result shouldBe AssistantReply(
                    text = "The reply",
                    model = "fake-model",
                    finishReason = "stop",
                )
            }

            Then("it sends the configured model and temperature") {
                val request = scenario.receivedRequests.single()

                request.model shouldBe "fake-model"
                request.temperature shouldBe 0.0
            }

            Then("it sends the system and user messages") {
                val request = scenario.receivedRequests.single()

                request.messages.map { it.role to it.content } shouldBe listOf(
                    "system" to "Answer concisely.",
                    "user" to "Explain RAG.",
                )
            }
        }
    }

    Given("a harness without a system instruction") {

        val (harness, scenario) = ChatHarnessScenario.Builder()
            .withModel("fake-model")
            .build()

        When("the harness receives a user prompt") {

            harness.respond(UserPrompt("Hello"))

            Then("it sends only the user message") {
                val request = scenario.receivedRequests.single()

                request.messages.map { it.role to it.content } shouldBe listOf(
                    "user" to "Hello",
                )
            }
        }
    }

    Given("a harness with a blank system instruction") {

        val (harness, scenario) = ChatHarnessScenario.Builder()
            .withModel("fake-model")
            .withBlankSystemInstruction()
            .build()

        When("the harness receives a user prompt") {

            harness.respond(UserPrompt("Hello"))

            Then("it does not send an empty system message") {
                val request = scenario.receivedRequests.single()

                request.messages.map { it.role to it.content } shouldBe listOf(
                    "user" to "Hello",
                )
            }
        }
    }

    Given("a blank user prompt") {

        val (harness, scenario) = ChatHarnessScenario.Builder()
            .withModel("fake-model")
            .build()

        When("the harness tries to respond") {

            val result = runCatching {
                harness.respond(UserPrompt("   "))
            }

            Then("it fails without calling the model") {
                val error = result.exceptionOrNull().shouldBeInstanceOf<IllegalArgumentException>()

                error.message shouldBe "User prompt must not be blank"
                scenario.receivedRequests.shouldBeEmpty()
            }
        }
    }

})

private class ChatHarnessScenario(
    private val llm: FakeLlmClient,
) {
    val receivedRequests: List<ChatCompletionRequest>
        get() = llm.receivedRequests

    class Builder {
        private var model: String = ""
        private var systemInstruction: String? = null
        private val fakeLlmBuilder = FakeLlmClient.Builder()

        fun withModel(model: String): Builder {
            this.model = model
            fakeLlmBuilder.withModel(model)
            return this
        }

        fun withReply(reply: String): Builder {
            fakeLlmBuilder.withReply(reply)
            return this
        }

        fun withFinishReasonStop(): Builder {
            fakeLlmBuilder.withFinishReasonStop()
            return this
        }

        fun withSystemInstruction(systemInstruction: String): Builder {
            this.systemInstruction = systemInstruction
            return this
        }

        fun withBlankSystemInstruction() : Builder {
            this.systemInstruction = "   "
            return this
        }

        fun build(): Pair<ChatHarness, ChatHarnessScenario> {
            val llm = fakeLlmBuilder.build()

            val harness = ChatHarness(
                llmClient = llm,
                model = model,
                systemInstruction = systemInstruction,
            )

            return harness to ChatHarnessScenario(llm)
        }
    }
}
