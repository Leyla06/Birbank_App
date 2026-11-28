package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class LoanDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val remainingAmount: Double = 0.0,
    val monthlyPayment: Double = 0.0,
    val nextPaymentDate: String = "",
    val currency: String = "AZN"
)