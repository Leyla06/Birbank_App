package com.example.birbank_app.domain.model

data class TransactionFilter(
    val type: TransactionType? = null,
    val cardLast4: String? = null
) {
    fun applyTo(transactions: List<Transaction>): List<Transaction> =
        transactions.filter { transaction ->
            (type == null || transaction.type == type) &&
                    (cardLast4 == null || transaction.cardLast4 == cardLast4)
        }
}