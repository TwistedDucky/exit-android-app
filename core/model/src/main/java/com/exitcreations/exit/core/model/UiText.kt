package com.exitcreations.exit.core.model

import android.content.Context

sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    data class StringResource(val resId: Int, val args: List<Any> = emptyList()) : UiText

    fun asString(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(resId, *args.toTypedArray())
    }
}
