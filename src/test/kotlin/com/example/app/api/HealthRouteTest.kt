package com.example.app.api

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication

class HealthRouteTest : BehaviorSpec({
  Given("a running application") {
      When("the health endpoint is requested") {
          Then("it returns an OK response") {
              testApplication {
                  application {
                      httpApi()
                  }

                  val response = client.get("/health")

                  response.status shouldBe HttpStatusCode.OK
                  response.bodyAsText() shouldBe """{"status":"ok"}"""
              }
          }
      }
  }
})
