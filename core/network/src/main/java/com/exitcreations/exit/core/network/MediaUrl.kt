package com.exitcreations.exit.core.network

object MediaUrl {
    fun normalize(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val regex = Regex("^(https?://[^/]+?:\\d+)([A-Za-z])")
        return url.replace(regex) { matchResult ->
            "${matchResult.groupValues[1]}/${matchResult.groupValues[2]}"
        }
    }
}
