package com.example.birbank_app.presentation.utils

fun formatPhone(raw: String): String {
    val digits = raw.removePrefix("+994")
    if (!raw.startsWith("+994") || digits.length != 9) return raw
    return "+994 ${digits.substring(0, 2)} ${digits.substring(2, 5)} ${digits.substring(5, 7)} ${digits.substring(7)}"
}

