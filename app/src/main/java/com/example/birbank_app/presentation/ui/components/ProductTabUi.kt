package com.example.birbank_app.presentation.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BankProductType

data class ProductTabUi(
    val type: BankProductType,
    @StringRes val label: Int,
    @StringRes val title: Int,
    val bullets: List<Int>,
    val icon: ImageVector
)

fun BankProductType.toUi(): ProductTabUi = when (this) {
    BankProductType.LOANS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_loans,
        title = R.string.more_loan_title,
        bullets = listOf(R.string.more_loan_b1, R.string.more_loan_b2, R.string.more_loan_b3),
        icon = Icons.Default.RequestQuote
    )
    BankProductType.CARDS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_cards,
        title = R.string.more_cards_title,
        bullets = listOf(R.string.more_cards_b1, R.string.more_cards_b2, R.string.more_cards_b3),
        icon = Icons.Default.CreditCard
    )
    BankProductType.SAVINGS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_savings,
        title = R.string.more_savings_title,
        bullets = listOf(R.string.more_savings_b1, R.string.more_savings_b2, R.string.more_savings_b3),
        icon = Icons.Default.Savings
    )
    BankProductType.MOBILE_ACCOUNTS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_mobile,
        title = R.string.more_mobile_title,
        bullets = listOf(R.string.more_mobile_b1, R.string.more_mobile_b2, R.string.more_mobile_b3),
        icon = Icons.Default.PhoneAndroid
    )
    BankProductType.INSURANCE -> ProductTabUi(
        type = this,
        label = R.string.more_tab_insurance,
        title = R.string.more_insurance_title,
        bullets = listOf(R.string.more_insurance_b1, R.string.more_insurance_b2, R.string.more_insurance_b3),
        icon = Icons.Default.Umbrella
    )
    BankProductType.ACCOUNTS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_accounts,
        title = R.string.more_accounts_title,
        bullets = listOf(R.string.more_accounts_b1, R.string.more_accounts_b2, R.string.more_accounts_b3),
        icon = Icons.Default.AccountBalanceWallet
    )
    BankProductType.INVESTMENTS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_investments,
        title = R.string.more_invest_title,
        bullets = listOf(R.string.more_invest_b1, R.string.more_invest_b2, R.string.more_invest_b3),
        icon = Icons.Default.ShowChart
    )
    BankProductType.BUSINESS -> ProductTabUi(
        type = this,
        label = R.string.more_tab_business,
        title = R.string.more_business_title,
        bullets = listOf(R.string.more_business_b1, R.string.more_business_b2, R.string.more_business_b3),
        icon = Icons.Default.BusinessCenter
    )
}

val productTabs: List<ProductTabUi> = BankProductType.entries.map { it.toUi() }