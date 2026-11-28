package com.example.birbank_app.presentation.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.ui.theme.BirTheme

enum class HomeService(@StringRes val label: Int, val icon: ImageVector) {
    ORDER_PRODUCT(R.string.svc_order_product, Icons.Outlined.Add),
    GET_MONEY(R.string.svc_get_money, Icons.Outlined.AccountBalanceWallet),
    ORDER_CARD(R.string.svc_order_card, Icons.Outlined.CreditCard),
    SAVE_MONEY(R.string.svc_save_money, Icons.Outlined.Savings),
    FLIGHTS(R.string.svc_flights, Icons.Outlined.Flight),
    OPEN_ACCOUNT(R.string.svc_open_account, Icons.Outlined.AccountBalance),
    INVEST(R.string.svc_invest, Icons.Outlined.TrendingUp),
    BUSINESS(R.string.svc_business, Icons.Outlined.BusinessCenter),
    GET_INSURANCE(R.string.svc_insurance, Icons.Outlined.HealthAndSafety),
    CURRENCY_EXCHANGE(R.string.svc_currency, Icons.Outlined.CurrencyExchange),
    GET_ESIM(R.string.svc_esim, Icons.Outlined.SimCard),
    ORDER_DOCUMENTS(R.string.svc_documents, Icons.Outlined.Description),
    BRANCHES_ATMS(R.string.svc_branches, Icons.Outlined.AccountBalance)
}

@Composable
fun ProductsServicesSection(onServiceClick: (HomeService) -> Unit) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_products_services),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            items(HomeService.entries, key = { it.name }) { service ->
                ServiceItem(service = service, onClick = { onServiceClick(service) })
            }
        }
    }
}

@Composable
private fun ServiceItem(service: HomeService, onClick: () -> Unit) {
    val colors = BirTheme.colors
    val title = stringResource(service.label)
    Column(
        modifier = Modifier
            .width(84.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFE9EEF6), Color(0xFFF3F5F9)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = service.icon,
                contentDescription = title,
                tint = colors.brand,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp
        )
    }
}