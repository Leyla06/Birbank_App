package com.example.birbank_app.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.TransactionCategory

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
    val icon: Any,
    val iconUrl: String?,
    val amountText: String,
    val isIncome: Boolean,
    val cardLast4: String? = null,
    @DrawableRes val logoRes: Int? = null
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