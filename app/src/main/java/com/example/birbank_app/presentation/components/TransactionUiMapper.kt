package com.example.birbank_app.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BankBins
import com.example.birbank_app.domain.model.PhoneNumber
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.model.TransactionCategory
import com.example.birbank_app.domain.model.TransactionType
import com.example.birbank_app.presentation.screen.transfers.bankLogo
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

    val cardDigits = title.cardDigitsOrNull()
    val phone = if (cardDigits == null) title.nationalPhoneOrNull() else null
    val bank = cardDigits?.let { BankBins.find(it) }
    val operator = phone?.let { PhoneNumber.operatorOf(it).ifBlank { null } }
        ?: if (cardDigits == null) operatorByName(title) else null

    return TransactionItemUi(
        id = id,
        title = when {
            cardDigits != null -> "• ${cardDigits.takeLast(4)}"
            phone != null -> formatPhone(phone)
            else -> title
        },
        timeText = Instant.ofEpochMilli(createdAtMillis).atZone(zone).format(TimeFormatter),
        categoryLabel = categoryUi.label,
        icon = when {
            cardDigits != null -> R.drawable.birbank_cart
            phone != null -> Icons.Default.Phone
            else -> categoryUi.icon
        },
        iconUrl = if (cardDigits != null || phone != null) null else iconUrl,
        amountText = if (isIncome) "+$amountText" else amountText,
        isIncome = isIncome,
        cardLast4 = cardLast4,
        logoRes = bank?.let { bankLogo(it.code) } ?: operatorLogo(operator)
    )
}

private fun String.cardDigitsOrNull(): String? {
    if (!all { it.isDigit() || it == ' ' || it == '-' }) return null
    return filter(Char::isDigit).takeIf { it.length in 13..19 }
}

private fun String.nationalPhoneOrNull(): String? {
    if (!all { it.isDigit() || it == '+' || it == ' ' || it == '-' }) return null
    return PhoneNumber.normalizePhone(this).takeIf { it.length == PhoneNumber.NATIONAL_LENGTH }
}

private fun formatPhone(national: String): String =
    "+994 ${national.substring(0, 2)} ${national.substring(2, 5)} " +
            "${national.substring(5, 7)} ${national.substring(7, 9)}"

private fun operatorByName(text: String): String? {
    val t = text.lowercase()
    return when {
        "azercell" in t -> "Azercell"
        "bakcell" in t -> "Bakcell"
        "naxtel" in t -> "Naxtel"
        Regex("\\bnar\\b").containsMatchIn(t) -> "Nar"
        else -> null
    }
}