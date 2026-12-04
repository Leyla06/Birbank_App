package com.example.birbank_app.presentation.screen.queue

import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.model.QueueReservation
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class QueueStep {
    MENU,
    CUSTOMER_TYPE,
    SERVICE_TYPE,
    QUEUE_DETAILS,
    CONFIRMATION,
    MY_RESERVATIONS
}

enum class PickerType {
    BRANCH,
    DATE,
    TIME
}
object QueueCatalog {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val allSlots: List<LocalTime> = buildList {
        var current = LocalTime.of(9, 0)
        val lastSlot = LocalTime.of(17, 30)
        while (!current.isAfter(lastSlot)) {
            add(current)
            current = current.plusMinutes(30)
        }
    }

    val individualServices = listOf(
        "BirBank",
        "Cash loan",
        "Currency exchange",
        "Deposit clearance",
        "Deposit safes",
        "Money transfers",
        "Mortgage",
        "Obtaining of a plastic card",
        "Opening a bank account",
        "Other account transactions",
        "Other deposit operations",
        "Plastic card order"
    )

    val legalEntityServices = listOf(
        "Account operations",
        "Connection to \"CustomerBank\" system",
        "Deposit operations",
        "Domestic money transfers",
        "Get salary cards",
        "Getting a checkbook",
        "International money transfer",
        "Loan application",
        "Order salary card"
    )

    val branches = listOf(
        "Gubadli branch",
        "Sumgayit branch",
        "28 May branch",
        "Nizami branch",
        "Khatai branch"
    )

    fun availableDates(
        today: LocalDate = LocalDate.now(),
        now: LocalTime = LocalTime.now(),
        daysCount: Int = 7
    ): List<String> {
        val result = mutableListOf<String>()
        var cursor = today
        while (result.size < daysCount) {
            if (cursor.dayOfWeek != DayOfWeek.SUNDAY) {
                val formatted = cursor.format(dateFormatter)
                if (availableTimes(formatted, today, now).isNotEmpty()) {
                    result.add(formatted)
                }
            }
            cursor = cursor.plusDays(1)
        }
        return result
    }

    fun availableTimes(
        selectedDate: String,
        today: LocalDate = LocalDate.now(),
        now: LocalTime = LocalTime.now()
    ): List<String> {
        val parsedDate = runCatching { LocalDate.parse(selectedDate, dateFormatter) }.getOrNull()
            ?: return allSlots.map { it.format(timeFormatter) }
        val minTime = if (parsedDate == today) {
            now.plusHours(1)
        } else {
            LocalTime.MIN
        }
        return allSlots
            .filter { !it.isBefore(minTime) }
            .map { it.format(timeFormatter) }
    }
}

data class QueueUiState(
    val step: QueueStep = QueueStep.MENU,
    val customerType: CustomerType = CustomerType.INDIVIDUALS,
    val serviceType: String = "BirBank",
    val branchName: String = QueueCatalog.branches.first(),
    val availableDates: List<String> = emptyList(),
    val availableTimes: List<String> = emptyList(),
    val date: String = "",
    val time: String = "",
    val activePicker: PickerType? = null,
    val reservations: List<QueueReservation> = emptyList(),
    val lastConfirmedReservation: QueueReservation? = null,
    val confirmState: UiState<QueueReservation> = UiState.Idle
) {
    val isConfirming: Boolean get() = confirmState.isLoading
}