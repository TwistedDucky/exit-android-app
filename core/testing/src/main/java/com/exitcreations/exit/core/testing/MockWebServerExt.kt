package com.exitcreations.exit.core.testing

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

fun MockWebServer.enqueueResponse(fileName: String, code: Int = 200) {
    val body = FixtureLoader.loadString(fileName)
    enqueue(MockResponse().setResponseCode(code).setBody(body))
}
