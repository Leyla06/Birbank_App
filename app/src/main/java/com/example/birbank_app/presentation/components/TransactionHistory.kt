package com.example.birbank_app.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.birbank_app.R
import com.example.birbank_app.presentation.screen.transfers.bankLogo
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.shimmer

fun LazyListScope.transactionHistoryItems(
    isLoading: Boolean,
    months: List<TransactionMonthUi>,
    @StringRes titleRes: Int? = R.string.history_title,
    showCardTag: Boolean = false
) {
    if (titleRes != null) {
        item(key = "history_title") {
            Text(
                text = stringResource(titleRes),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BirTheme.colors.textPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
            )
        }
    }
    when {
        isLoading -> items(4, key = { "history_skeleton_$it" }) { TransactionSkeleton() }
        months.isEmpty() -> item(key = "history_empty") {
            Text(
                text = stringResource(R.string.history_empty),
                fontSize = 14.sp,
                color = BirTheme.colors.textSecondary,
                modifier = Modifier.padding(16.dp)
            )
        }
        else -> months.forEach { month ->
            item(key = month.key) { MonthHeader(month) }
            month.days.forEach { day ->
                item(key = "${month.key}_${day.key}") { DayHeader(day) }
                items(day.items, key = { "tx_${it.id}" }) { TransactionRow(it, showCardTag) }
            }
        }
    }
}
@Composable
private fun MonthHeader(month: TransactionMonthUi) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
        Text(
            text = month.title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Text(
            text = stringResource(R.string.history_spent, month.spentText),
            fontSize = 13.sp,
            color = colors.textSecondary
        )
    }
}
@Composable
private fun DayHeader(day: TransactionDayUi) {
    Text(
        text = day.dateText,
        fontSize = 13.sp,
        color = BirTheme.colors.textSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}
@Composable
private fun TransactionRow(item: TransactionItemUi, showCardTag: Boolean) {
    val colors = BirTheme.colors
    val category = stringResource(item.categoryLabel)
    val meta = buildString {
        append(item.timeText)
        append(" · ")
        append(category)
        if (showCardTag && item.cardLast4 != null) append(" · •${item.cardLast4}")
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            val logo = item.logoRes
            if (logo != null) {
                Image(
                    painter = painterResource(logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else {
                when (val icon = item.icon) {
                    is ImageVector -> Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(22.dp)
                    )
                    is Int -> Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(22.dp)
                    )
                    is Painter -> Icon(
                        painter = icon,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (item.iconUrl != null) {
                    AsyncImage(
                        model = item.iconUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 16.sp,
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = "${item.timeText} · ${stringResource(item.categoryLabel)}",
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = item.amountText,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (item.isIncome) colors.income else colors.textPrimary
        )
    }
}

@Composable
private fun TransactionSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).shimmer())
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Box(Modifier.width(140.dp).height(14.dp).clip(RoundedCornerShape(4.dp)).shimmer())
            Box(Modifier.width(90.dp).height(11.dp).clip(RoundedCornerShape(4.dp)).shimmer())
        }
        Box(Modifier.width(56.dp).height(16.dp).clip(RoundedCornerShape(4.dp)).shimmer())
    }
}