package com.example.birbank_app.domain.model

data class MobileLastPayment(
    val id: String,
    val title: String,
    val phone: String,
    val lastPaidAtMillis: Long = 0L
)

data class MobilePaymentCatalog(
    val myNumber: String,
    val lastPayments: List<MobileLastPayment>,
    val contacts: List<Contact>
)