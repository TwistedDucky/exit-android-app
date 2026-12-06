package com.exitcreations.exit.core.testing

import java.io.InputStreamReader

object FixtureLoader {
    fun loadString(fileName: String): String {
        val inputStream = javaClass.classLoader?.getResourceAsStream("fixtures/$fileName")
            ?: throw IllegalArgumentException("Fixture $fileName not found")
        return InputStreamReader(inputStream).readText()
    }
}
