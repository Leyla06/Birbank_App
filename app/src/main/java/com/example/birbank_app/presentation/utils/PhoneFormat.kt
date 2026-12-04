package com.example.birbank_app.presentation.utils

fun formatPhone(raw: String): String {
    val digits = raw.removePrefix("+994")
    if (!raw.startsWith("+994") || digits.length != 9) return raw
    return "+994 ${digits.substring(0, 2)} ${digits.substring(2, 5)} ${digits.substring(5, 7)} ${digits.substring(7)}"
}

fun normalizePhone(raw: String): String {
    val digits = raw.filter(Char::isDigit)
    return when {
        digits.length == 12 && digits.startsWith("994") -> digits.removePrefix("994")
        digits.length == 10 && digits.startsWith("0") -> digits.drop(1)
        else -> digits
    }
}