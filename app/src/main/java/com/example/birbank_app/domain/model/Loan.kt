package com.example.birbank_app.domain.model

data class Loan(
    val id: String,
    val title: String,
    val remainingAmount: Double,
    val monthlyPayment: Double,
    val nextPaymentDate: String,
    val currency: String
)
