package com.example.birbank_app.presentation.ui.components

import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.model.TransactionType
import com.example.birbank_app.presentation.utils.formatMoney
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val AzLocale: Locale = Locale.forLanguageTag("az")
private val MonthFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", AzLocale)
private val DayFormatter = DateTimeFormatter.ofPattern("d MMMM", AzLocale)
private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm", AzLocale)

fun List<Transaction>.toMonthsUi(zone: ZoneId = ZoneId.systemDefault()): List<TransactionMonthUi> =
    sortedByDescending { it.createdAtMillis }
        .groupBy { YearMonth.from(Instant.ofEpochMilli(it.createdAtMillis).atZone(zone)) }
        .map { (month, monthItems) ->
            val spent = monthItems
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount ?: 0.0 }
            TransactionMonthUi(
                key = "month_$month",
                title = month.format(MonthFormatter).replaceFirstChar { it.titlecase(AzLocale) },
                spentText = spent.formatMoney(monthItems.firstOrNull()?.currency ?: "AZN"),
                days = monthItems
                    .groupBy { Instant.ofEpochMilli(it.createdAtMillis).atZone(zone).toLocalDate() }
                    .map { (date, dayItems) ->
                        TransactionDayUi(
                            key = "day_$date",
                            dateText = date.format(DayFormatter),
                            items = dayItems.map { it.toItemUi(zone) }
                        )
                    }
            )
        }

private fun Transaction.toItemUi(zone: ZoneId): TransactionItemUi {
    val categoryUi = category.toUi()
    val isIncome = type == TransactionType.INCOME
    val amountText = (amount ?: 0.0).formatMoney(currency)
    return TransactionItemUi(
        id = id,
        title = title,
        timeText = Instant.ofEpochMilli(createdAtMillis).atZone(zone).format(TimeFormatter),
        categoryLabel = categoryUi.label,
        icon = categoryUi.icon,
        iconUrl = iconUrl,
        amountText = if (isIncome) "+$amountText" else amountText,
        isIncome = isIncome,
        cardLast4 = cardLast4
    )
}
