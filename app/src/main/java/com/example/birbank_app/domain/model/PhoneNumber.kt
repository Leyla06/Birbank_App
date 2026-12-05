package com.example.birbank_app.domain.model

object PhoneNumber {
    const val NATIONAL_LENGTH = 9
    const val COUNTRY_CODE = "+994"

    fun isValid(nationalNumber: String): Boolean =
        nationalNumber.length == NATIONAL_LENGTH && nationalNumber.all(Char::isDigit)

    fun toInternational(nationalNumber: String): String = COUNTRY_CODE + nationalNumber

    fun normalizePhone(raw: String): String {
        val digits = raw.filter(Char::isDigit)
        return when {
            digits.length == 12 && digits.startsWith("994") -> digits.removePrefix("994")
            digits.length == 10 && digits.startsWith("0") -> digits.drop(1)
            else -> digits
        }
    }
    fun operatorOf(number: String): String =
        when (number.removePrefix(COUNTRY_CODE).take(2)) {
            "50", "51", "10" -> "Azercell"
            "55", "99" -> "Bakcell"
            "70", "77" -> "Nar"
            "60" -> "Naxtel"
            else -> ""
        }
}