package com.example.birbank_app.domain.model

object PhoneNumber {
    const val NATIONAL_LENGTH = 9
    const val COUNTRY_CODE = "+994"

    fun isValid(nationalNumber: String): Boolean =
        nationalNumber.length == NATIONAL_LENGTH && nationalNumber.all(Char::isDigit)

    fun toInternational(nationalNumber: String): String = COUNTRY_CODE + nationalNumber
}