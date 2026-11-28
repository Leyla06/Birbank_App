package com.example.birbank_app.presentation.utils

object Format {
    fun maskPhone(fullPhone: String): String {
        val national = fullPhone.removePrefix("+994")
        if (national.length < 4) return fullPhone
        return "+994 ${national.take(2)} *** ** ${national.takeLast(2)}"
    }
}