package com.example.birbank_app.domain.model

import kotlin.math.pow

data class Loan(
    val id: String,
    val title: String,
    val remainingAmount: Double,
    val monthlyPayment: Double,
    val nextPaymentDate: String,
    val currency: String
)
object CashLoanTerms {
    const val MIN_AMOUNT = 100
    const val MAX_AMOUNT = 1200
    const val ANNUAL_RATE = 28.1
    const val FEE_PERCENT = 5
    const val INSURANCE_PRICE = 25.0
    val PERIODS = listOf(12, 24, 35)
    fun monthlyPayment(amount: Int, months: Int): Double {
        val rate = ANNUAL_RATE / 100 / 12
        return amount * rate / (1 - (1 + rate).pow(-months))
    }
    fun receivedAmount(amount: Int, insured: Boolean): Double =
        amount - amount * FEE_PERCENT / 100.0 - if (insured) INSURANCE_PRICE else 0.0
}