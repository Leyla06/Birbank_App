package com.example.birbank_app.domain.model

enum class TransferType {
    TO_CARD,
    BY_PHONE
}

enum class TransferMethod {
    M10,
    DOMESTIC_ACCOUNTS,
    ABROAD,
    REQUEST_FUNDS,
    ANIPAY
}

enum class PaymentCategoryType {
    MOBILE_OPERATORS,
    BAKIKART,
    INTERNET,
    TV,
    TELEPHONE,
    CREDIT,
    PARKING,
    TRANSPORT,
    GOVERNMENT,
    INSURANCE,
    EDUCATION,
    E_CASHIER,
    MTK,
    GAMES,
    BANKS,
    HEALTH_SPORT
}

data class Recipient(
    val id: String,
    val name: String?,
    val target: String,
    val type: TransferType
)