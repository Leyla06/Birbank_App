package com.example.birbank_app.data.mapper

import android.provider.BlockedNumberContract.isBlocked
import com.example.birbank_app.data.remote.dto.BankCardDto
import com.example.birbank_app.data.remote.dto.LoanDto
import com.example.birbank_app.data.remote.dto.MarketProductDto
import com.example.birbank_app.data.remote.dto.MobileNumberDto
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDesign
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import kotlin.math.roundToInt

fun BankCardDto.toDomain() = BankCard(
    id = id,
    name = name,
    maskedNumber = maskedNumber,
    balance = balance,
    currency = currency,
    design = CardDesign.entries.firstOrNull { it.name == design } ?: CardDesign.CASHBACK,
    receiveTransfersEnabled = receiveTransfersEnabled,
    isBlocked = isBlocked
)

fun LoanDto.toDomain() = Loan(
    id = id,
    title = title,
    remainingAmount = remainingAmount,
    monthlyPayment = monthlyPayment,
    nextPaymentDate = nextPaymentDate,
    currency = currency
)

fun MobileNumberDto.toDomain() = MobileNumber(
    id = id,
    number = number,
    operator = operator,
    name = name
)

fun MarketProductDto.toDomain(): MarketProduct {
    val discount = if (oldPrice != null && oldPrice > price && oldPrice > 0.0) {
        (((oldPrice - price) / oldPrice) * 100).roundToInt()
    } else 0

    return MarketProduct(
        id = id,
        name = name,
        imageUrl = imageUrl,
        price = price,
        oldPrice = oldPrice,
        discountPercent = discount,
        installmentText = installmentText
    )
}