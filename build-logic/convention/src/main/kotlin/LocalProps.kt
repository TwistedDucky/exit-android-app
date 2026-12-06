package com.exitcreations.exit.buildlogic

import java.io.File
import java.util.Properties

object LocalProps {
    fun getProperty(rootDir: File, key: String, envFallback: String): String {
        val localPropsFile = File(rootDir, "local.properties")
        if (localPropsFile.exists()) {
            val props = Properties()
            localPropsFile.inputStream().use { props.load(it) }
            val value = props.getProperty(key)
            if (!value.isNullOrBlank()) {
                return value
            }
        }
        return System.getenv(envFallback) ?: ""
    }
}
