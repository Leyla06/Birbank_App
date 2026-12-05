package com.example.birbank_app.domain.validation

import java.time.YearMonth

object CardValidator {
    const val NUMBER_LENGTH = 16
    const val EXPIRY_LENGTH = 4
    const val CVV_LENGTH = 3
    fun isValidNumber(number: String): Boolean =
        number.length == NUMBER_LENGTH && number.all(Char::isDigit) && passesLuan(number)
    fun isValidExpiry(expiry: String, now: YearMonth = YearMonth.now()): Boolean {
        if (expiry.length != EXPIRY_LENGTH || !expiry.all(Char::isDigit)) return false
        val month = expiry.take(2).toInt()
        val year = 2000 + expiry.takeLast(2).toInt()
        if (month !in 1..12) return false
        return !YearMonth.of(year, month).isBefore(now)
    }
    fun isValidCvv(cvv: String): Boolean =
        cvv.length == CVV_LENGTH && cvv.all(Char::isDigit)
    private fun passesLuan(number: String): Boolean {
        var sum = 0
        number.reversed().forEachIndexed { index, char ->
            var digit = char.digitToInt()
            if (index % 2 == 1) {
                digit *= 2
                if (digit > 9) digit -= 9
            }
            sum += digit
        }
        return sum % 10 == 0
    }
}