package com.example.birbank_app.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.CardDesign
import com.example.birbank_app.domain.model.TransactionCategory

data class CardActionUi(
    val action: CardAction,
    @StringRes val label: Int,
    val icon: ImageVector
)
val quickActions: List<CardActionUi> = listOf(
    CardActionUi(CardAction.TRANSFER, R.string.card_action_transfer, Icons.Default.SwapHoriz),
    CardActionUi(CardAction.PAYMENTS, R.string.card_action_payments, Icons.Default.Payments),
    CardActionUi(CardAction.TOP_UP, R.string.card_action_top_up, Icons.Default.Add)
)
val securityActions: List<CardActionUi> = listOf(
    CardActionUi(CardAction.BLOCK_CARD, R.string.sec_block, Icons.Default.Lock),
    CardActionUi(CardAction.THREE_D_SECURE, R.string.sec_3d, Icons.Default.VerifiedUser),
    CardActionUi(CardAction.GOOGLE_PAY, R.string.sec_google_pay, Icons.Default.Payment),
    CardActionUi(CardAction.CHANGE_PIN, R.string.sec_change_pin, Icons.Default.Password),
    CardActionUi(CardAction.RESET_PIN_ATTEMPTS, R.string.sec_reset_pin, Icons.Default.RestartAlt),
    CardActionUi(CardAction.SPENDING_LIMIT, R.string.sec_limit, Icons.Default.Speed),
    CardActionUi(CardAction.SMS_BANKING, R.string.sec_sms, Icons.Default.Sms)
)
val otherActions: List<CardActionUi> = listOf(
    CardActionUi(CardAction.ANIPAY_TRANSFERS, R.string.other_anipay, Icons.Default.Bolt),
    CardActionUi(CardAction.RECEIVE_TRANSFERS, R.string.other_receive, Icons.Default.AccountBalanceWallet),
    CardActionUi(CardAction.REISSUE_CARD, R.string.other_reissue, Icons.Default.Autorenew),
    CardActionUi(CardAction.CREDIT_LIMIT, R.string.other_credit_limit, Icons.Default.TrendingUp),
    CardActionUi(CardAction.ORDER_PHYSICAL, R.string.other_order_physical, Icons.Default.CreditCard),
    CardActionUi(CardAction.REQUISITES, R.string.other_requisites, Icons.Default.Description),
    CardActionUi(CardAction.ACCOUNT_STATEMENT, R.string.other_statement, Icons.Default.Receipt),
    CardActionUi(CardAction.RENAME, R.string.other_rename, Icons.Default.Edit),
    CardActionUi(CardAction.HIDE, R.string.other_hide, Icons.Default.VisibilityOff),
    CardActionUi(CardAction.GENERATE_QR, R.string.other_qr, Icons.Default.QrCode),
    CardActionUi(CardAction.CLOSE_CARD, R.string.other_close, Icons.Default.Cancel)
)
@DrawableRes
fun CardDesign.toDrawable(): Int = when (this) {
    CardDesign.CASHBACK -> R.drawable.birbank_card
}
data class TransactionCategoryUi(
    @StringRes val label: Int,
    val icon: ImageVector
)

fun TransactionCategory.toUi(): TransactionCategoryUi = when (this) {
    TransactionCategory.TRANSFER -> TransactionCategoryUi(R.string.cat_transfer, Icons.Default.SwapHoriz)
    TransactionCategory.PAYMENT -> TransactionCategoryUi(R.string.cat_payment, Icons.Default.Payments)
    TransactionCategory.TOP_UP -> TransactionCategoryUi(R.string.cat_top_up, Icons.Default.Add)
    TransactionCategory.CASHBACK -> TransactionCategoryUi(R.string.cat_cashback, Icons.Default.Redeem)
    TransactionCategory.SHOPPING -> TransactionCategoryUi(R.string.cat_shopping, Icons.Default.ShoppingBag)
    TransactionCategory.FOOD -> TransactionCategoryUi(R.string.cat_food, Icons.Default.Restaurant)
    TransactionCategory.TRANSPORT -> TransactionCategoryUi(R.string.cat_transport, Icons.Default.DirectionsBus)
    TransactionCategory.OTHER -> TransactionCategoryUi(R.string.cat_other, Icons.Default.Receipt)
}
data class TransactionItemUi(
    val id: String,
    val title: String,
    val timeText: String,
    @StringRes val categoryLabel: Int,
    val icon: ImageVector,
    val iconUrl: String?,
    val amountText: String,
    val isIncome: Boolean,
    val cardLast4: String? = null
)
data class TransactionDayUi(
    val key: String,
    val dateText: String,
    val items: List<TransactionItemUi>
)
data class TransactionMonthUi(
    val key: String,
    val title: String,
    val spentText: String,
    val days: List<TransactionDayUi>
)
