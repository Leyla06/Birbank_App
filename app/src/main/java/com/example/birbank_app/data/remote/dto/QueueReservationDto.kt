package com.example.birbank_app.data.remote.dto

import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.model.QueueReservation

data class QueueReservationDto(
    val id: String = "",
    val ticketNumber: String = "",
    val phone: String = "",
    val customerType: String = CustomerType.INDIVIDUALS.name,
    val serviceType: String = "",
    val branchName: String = "",
    val date: String = "",
    val time: String = "",
    val createdAtMillis: Long = 0L
) {
    fun toDomain(): QueueReservation = QueueReservation(
        id = id,
        ticketNumber = ticketNumber,
        phone = phone,
        customerType = CustomerType.entries.firstOrNull { it.name == customerType }
            ?: CustomerType.INDIVIDUALS,
        serviceType = serviceType,
        branchName = branchName,
        date = date,
        time = time,
        createdAtMillis = createdAtMillis
    )
}