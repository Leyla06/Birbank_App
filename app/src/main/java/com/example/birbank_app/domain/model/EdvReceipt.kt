package com.example.birbank_app.domain.model

data class EdvReceipt(
    val id: String,
    val title: String,
    val amount: Double,
    val createdAtMillis: Long,
    val isPending: Boolean
)
fun List<EdvReceipt>.refundedTotal(): Double =
    filter { !it.isPending }.sumOf { it.amount }