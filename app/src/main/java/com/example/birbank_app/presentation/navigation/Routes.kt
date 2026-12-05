package com.example.birbank_app.presentation.navigation

import android.net.Uri

object Routes {
    const val ARG_PHONE = "phone"
    const val ARG_TARGET = "target"
    const val ARG_TYPE = "type"
    const val ARG_AMOUNT = "amount"
    const val ARG_CURRENCY = "currency"

    const val ARG_CARD_ID = "cardId"

    const val HISTORY = "history_screen/{$ARG_PHONE}"
    const val SPLASH = "splash_screen"
    const val LOGIN = "login_screen"
    const val OTP = "otp_screen/{$ARG_PHONE}"
    const val CREATE_PIN = "create_pin_screen/{$ARG_PHONE}"
    const val BIOMETRIC = "biometric_screen/{$ARG_PHONE}"
    const val PIN_LOGIN = "pin_login_screen/{$ARG_PHONE}"

    const val HOME = "home_screen/{$ARG_PHONE}"
    const val BENEFITS = "benefits_screen/{$ARG_PHONE}"
    const val QR_PAY = "qr_pay_screen/{$ARG_PHONE}"
    const val PAYMENTS = "payments_screen/{$ARG_PHONE}"
    const val MORE = "more_screen/{$ARG_PHONE}"
    const val MORE_SETTINGS = "more_settings_screen/{$ARG_PHONE}"
    const val CURRENCY_RATES = "currency_rates_screen/{$ARG_PHONE}"
    const val ONLINE_QUEUE = "online_queue_screen/{$ARG_PHONE}"
    const val TRANSFER_RECIPIENT = "transfer_recipient_screen/{$ARG_PHONE}"
    const val TRANSFER_AMOUNT = "transfer_amount_screen/{$ARG_PHONE}/{$ARG_TARGET}/{$ARG_TYPE}"
    const val TRANSFER_SUCCESS =
        "transfer_success_screen/{$ARG_PHONE}/{$ARG_TARGET}/{$ARG_TYPE}/{$ARG_AMOUNT}/{$ARG_CURRENCY}"
    const val CARD_DETAILS = "card_details_screen/{$ARG_PHONE}/{$ARG_CARD_ID}"
    const val PROFILE = "profile/{$ARG_PHONE}"
    const val EDV = "edv_screen/{$ARG_PHONE}"
    const val EDV_HISTORY = "edv_history_screen/{$ARG_PHONE}"
    const val CASH_LOAN = "cash_loan_screen/{$ARG_PHONE}"
    const val LOAN_SUCCESS = "loan_success_screen"
    const val APP_SETTINGS = "app_settings"
    const val SECURITY = "security"
    const val MOBILE_PAYMENT = "mobile_payment_screen/{$ARG_PHONE}"
    const val ARG_CATEGORY = "category"
    const val PARTNERS = "partners_screen/{$ARG_PHONE}?$ARG_CATEGORY={$ARG_CATEGORY}"
    const val ADD_MOBILE_NUMBER = "add_mobile_number_screen/{$ARG_PHONE}"
    const val ARG_CARD_MODE = "cardMode"
    const val LINK_CARD = "link_card_screen/{$ARG_PHONE}/{$ARG_CARD_MODE}"

    val bottomBarRoutes = setOf(HOME, BENEFITS, QR_PAY, PAYMENTS, MORE)

    fun otp(phone: String) = "otp_screen/${Uri.encode(phone)}"
    fun createPin(phone: String) = "create_pin_screen/${Uri.encode(phone)}"
    fun biometric(phone: String) = "biometric_screen/${Uri.encode(phone)}"
    fun pinLogin(phone: String) = "pin_login_screen/${Uri.encode(phone)}"

    fun home(phone: String) = "home_screen/${Uri.encode(phone)}"
    fun benefits(phone: String) = "benefits_screen/${Uri.encode(phone)}"
    fun qrPay(phone: String) = "qr_pay_screen/${Uri.encode(phone)}"
    fun payments(phone: String) = "payments_screen/${Uri.encode(phone)}"
    fun more(phone: String) = "more_screen/${Uri.encode(phone)}"
    fun moreSettings(phone: String) = "more_settings_screen/${Uri.encode(phone)}"
    fun currencyRates(phone: String) = "currency_rates_screen/${Uri.encode(phone)}"
    fun onlineQueue(phone: String) = "online_queue_screen/${Uri.encode(phone)}"
    fun history(phone: String) = "history_screen/${Uri.encode(phone)}"
    fun transferRecipient(phone: String) = "transfer_recipient_screen/${Uri.encode(phone)}"
    fun transferAmount(phone: String, target: String, type: String) =
        "transfer_amount_screen/${Uri.encode(phone)}/${Uri.encode(target)}/${Uri.encode(type)}"

    fun transferSuccess(phone: String, target: String, type: String, amountMinor: Long, currency: String) =
        "transfer_success_screen/${Uri.encode(phone)}/${Uri.encode(target)}/${Uri.encode(type)}/$amountMinor/${Uri.encode(currency)}"
    fun cardDetails(phone: String, cardId: String) =
        "card_details_screen/${Uri.encode(phone)}/${Uri.encode(cardId)}"
    fun profile(phone: String) = "profile/$phone"
    fun mobilePayment(phone: String) = "mobile_payment_screen/${Uri.encode(phone)}"
    fun partners(phone: String, category: String? = null): String {
        val base = "partners_screen/${Uri.encode(phone)}"
        return if (category.isNullOrBlank()) base else "$base?$ARG_CATEGORY=${Uri.encode(category)}"
    }
    fun edv(phone: String) = "edv_screen/${Uri.encode(phone)}"
    fun edvHistory(phone: String) = "edv_history_screen/${Uri.encode(phone)}"
    fun cashLoan(phone: String) = "cash_loan_screen/${Uri.encode(phone)}"
    fun addMobileNumber(phone: String) = "add_mobile_number_screen/${Uri.encode(phone)}"
    fun linkCard(phone: String, mode: String) =
        "link_card_screen/${Uri.encode(phone)}/${Uri.encode(mode)}"
}