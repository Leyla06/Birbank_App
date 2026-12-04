package com.example.birbank_app.presentation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.presentation.components.BankCardThumb
import com.example.birbank_app.presentation.components.CardBlockedBadge
import com.example.birbank_app.presentation.theme.BirTheme
import kotlin.math.abs

@Composable
fun CardsSection(
    cards: List<BankCard>,
    onAddProductClick: () -> Unit,
    onCardClick: (cardId: String) -> Unit
) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        HomeSectionHeader(
            title = R.string.home_cards_and_accounts,
            onAddClick = onAddProductClick,
            addDescription = stringResource(R.string.home_add_card)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cards.forEach { card ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onCardClick(card.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            BankCardThumb(last4 = card.maskedNumber.takeLast(4))
                            if (card.isBlocked) {
                                CardBlockedBadge(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MoneyText(amount = card.balance, currency = card.currency)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = card.name,
                                fontSize = 13.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RectangularCardBadge(
    last4: String,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .size(width = 68.dp, height = 44.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF232326),
                        accentColor.copy(alpha = 0.85f)
                    )
                )
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = "•$last4",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun MoneyText(amount: Double, currency: String, modifier: Modifier = Modifier) {
    val symbol = if (currency.equals("AZN", ignoreCase = true)) "₼" else currency
    val totalMinor = Math.round(amount * 100)
    val sign = if (totalMinor < 0) "-" else ""
    val absMinor = abs(totalMinor)
    val whole = (absMinor / 100).toString().reversed().chunked(3).joinToString("\u00A0").reversed()
    val cents = (absMinor % 100).toString().padStart(2, '0')
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)) {
                append("$sign$whole")
            }
            withStyle(SpanStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)) {
                append(",$cents\u00A0$symbol")
            }
        },
        color = BirTheme.colors.textPrimary,
        modifier = modifier
    )
}

@Composable
fun CardsErrorMessage() {
    val colors = BirTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.home_load_error),
                fontSize = 14.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun CardSkeleton() {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 68.dp, height = 44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.chip)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.chip)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.chip)
            )
        }
    }
}