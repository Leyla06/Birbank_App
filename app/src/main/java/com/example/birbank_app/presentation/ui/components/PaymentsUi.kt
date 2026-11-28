package com.example.birbank_app.presentation.ui.components

import android.R.attr.id
import android.R.attr.title
import android.R.attr.type
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.PaymentCategoryType
import com.example.birbank_app.domain.model.TransferMethod
import com.example.birbank_app.domain.model.TransferType

data class TransferTypeUi(
    val type: TransferType,
    @StringRes val label: Int,
    @StringRes val placeholder: Int,
    val icon: ImageVector
)

fun TransferType.toUi(): TransferTypeUi = when (this) {
    TransferType.TO_CARD -> TransferTypeUi(
        type = this,
        label = R.string.pay_tab_to_card,
        placeholder = R.string.pay_input_card,
        icon = Icons.Default.CreditCard
    )
    TransferType.BY_PHONE -> TransferTypeUi(
        type = this,
        label = R.string.pay_tab_by_phone,
        placeholder = R.string.pay_input_phone,
        icon = Icons.Default.PhoneAndroid
    )
}

val transferTypes: List<TransferTypeUi> = TransferType.entries.map { it.toUi() }

data class TransferMethodUi(
    val type: TransferMethod,
    @StringRes val title: Int,
    val icon: ImageVector,
    val action: PaymentsAction
)

fun TransferMethod.toUi(): TransferMethodUi = when (this) {
    TransferMethod.M10 -> TransferMethodUi(
        type = this,
        title = R.string.pay_opt_m10,
        icon = Icons.Default.PhoneAndroid,
        action = PaymentsAction.TRANSFER_M10
    )
    TransferMethod.DOMESTIC_ACCOUNTS -> TransferMethodUi(
        type = this,
        title = R.string.pay_opt_domestic,
        icon = Icons.Default.Description,
        action = PaymentsAction.TRANSFER_DOMESTIC
    )
    TransferMethod.ABROAD -> TransferMethodUi(
        type = this,
        title = R.string.pay_opt_abroad,
        icon = Icons.Default.Public,
        action = PaymentsAction.TRANSFER_ABROAD
    )
    TransferMethod.REQUEST_FUNDS -> TransferMethodUi(
        type = this,
        title = R.string.pay_opt_request,
        icon = Icons.Default.People,
        action = PaymentsAction.REQUEST_FUNDS
    )
    TransferMethod.ANIPAY -> TransferMethodUi(
        type = this,
        title = R.string.pay_opt_anipay,
        icon = Icons.Default.SwapHoriz,
        action = PaymentsAction.ANIPAY
    )
}

val transferMethods: List<TransferMethodUi> = TransferMethod.entries.map { it.toUi() }

data class PaymentCategoryUi(
    val type: PaymentCategoryType,
    @StringRes val title: Int,
    val icon: ImageVector
)

fun PaymentCategoryType.toUi(): PaymentCategoryUi = when (this) {
    PaymentCategoryType.MOBILE_OPERATORS -> PaymentCategoryUi(this, R.string.pay_cat_mobile, Icons.Default.PhoneAndroid)
    PaymentCategoryType.BAKIKART -> PaymentCategoryUi(this, R.string.pay_cat_bakikart, Icons.Default.CreditCard)
    PaymentCategoryType.INTERNET -> PaymentCategoryUi(this, R.string.pay_cat_internet, Icons.Default.Wifi)
    PaymentCategoryType.TV -> PaymentCategoryUi(this, R.string.pay_cat_tv, Icons.Default.Tv)
    PaymentCategoryType.TELEPHONE -> PaymentCategoryUi(this, R.string.pay_cat_telephone, Icons.Default.Phone)
    PaymentCategoryType.CREDIT -> PaymentCategoryUi(this, R.string.pay_cat_credit, Icons.Default.RequestQuote)
    PaymentCategoryType.PARKING -> PaymentCategoryUi(this, R.string.pay_cat_parking, Icons.Default.LocalParking)
    PaymentCategoryType.TRANSPORT -> PaymentCategoryUi(this, R.string.pay_cat_transport, Icons.Default.DirectionsBus)
    PaymentCategoryType.GOVERNMENT -> PaymentCategoryUi(this, R.string.pay_cat_government, Icons.Default.AccountBalance)
    PaymentCategoryType.INSURANCE -> PaymentCategoryUi(this, R.string.pay_cat_insurance, Icons.Default.Shield)
    PaymentCategoryType.EDUCATION -> PaymentCategoryUi(this, R.string.pay_cat_education, Icons.Default.School)
    PaymentCategoryType.E_CASHIER -> PaymentCategoryUi(this, R.string.pay_cat_ecashier, Icons.Default.PointOfSale)
    PaymentCategoryType.MTK -> PaymentCategoryUi(this, R.string.pay_cat_mtk, Icons.Default.Apartment)
    PaymentCategoryType.GAMES -> PaymentCategoryUi(this, R.string.pay_cat_games, Icons.Default.SportsEsports)
    PaymentCategoryType.BANKS -> PaymentCategoryUi(this, R.string.pay_cat_banks, Icons.Default.AccountBalance)
    PaymentCategoryType.HEALTH_SPORT -> PaymentCategoryUi(this, R.string.pay_cat_health, Icons.Default.FitnessCenter)
}
val paymentCategories: List<PaymentCategoryUi> = PaymentCategoryType.entries.map { it.toUi() }