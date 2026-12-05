package com.example.birbank_app.domain.repository

interface LoanRepository {
    suspend fun createCashLoan(phoneNumber: String, amount: Double, monthlyPayment: Double)
}