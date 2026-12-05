package com.example.birbank_app.domain.model

data class NewCard(
    val name: String,
    val number: String,
    val expiry: String
) {
    val maskedNumber: String
        get() = number
            .mapIndexed { index, char -> if (index in 6..11) '*' else char }
            .chunked(4)
            .joinToString(" ") { chunk -> chunk.joinToString("") }
    val formattedExpiry: String
        get() = "${expiry.take(2)}/${expiry.takeLast(2)}"
}
class DuplicateCardException : Exception("Card is already added")