package com.example.app

import com.example.app.api.httpApi
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main(args: Array<String>): Unit {
    embeddedServer(Netty, port = 8000, module = Application::httpApi).start(wait = true)
}
