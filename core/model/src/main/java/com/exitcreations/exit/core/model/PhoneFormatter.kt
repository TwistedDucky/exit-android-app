package com.exitcreations.exit.core.model

object PhoneFormatter {
    fun toApi(phone: String?): String {
        if (phone.isNullOrBlank()) return ""
        val digits = phone.filter { it.isDigit() }
        return if (digits.startsWith("91") && digits.length > 10) {
            digits.substring(digits.length - 10)
        } else if (digits.length > 10) {
            digits.takeLast(10)
        } else {
            digits
        }
    }

    fun toDisplay(phone: String?): String {
        val tenDigits = toApi(phone)
        if (tenDigits.length != 10) return phone ?: ""
        return "+91 ${tenDigits.substring(0, 5)} ${tenDigits.substring(5)}"
    }
}
