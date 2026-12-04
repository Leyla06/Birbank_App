package com.example.birbank_app.domain.model

enum class CustomerType(val label: String) {
    INDIVIDUALS("Individuals"),
    LEGAL_ENTITY("Legal entity / Entrepreneur")
}

data class QueueReservation(
    val id: String = "",
    val ticketNumber: String = "",
    val phone: String = "",
    val customerType: CustomerType = CustomerType.INDIVIDUALS,
    val serviceType: String = "",
    val branchName: String = "",
    val date: String = "",
    val time: String = "",
    val createdAtMillis: Long = 0L
)