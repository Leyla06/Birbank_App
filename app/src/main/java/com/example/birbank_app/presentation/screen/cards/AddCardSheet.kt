package com.example.birbank_app.presentation.screen.cards

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.theme.BirTheme

private val FreeBadgeBackground = Color(0xFFE6F6EC)
private val FreeBadgeText = Color(0xFF1FA34A)

private data class CardProductUi(
    val name: String,
    val isFree: Boolean,
    val limit: Int,
    @StringRes val description: Int
)

private enum class CardCategoryUi(
    @StringRes val label: Int,
    val products: List<CardProductUi>
) {
    DAILY(
        R.string.add_card_tab_daily,
        listOf(
            CardProductUi("Birbank Cashback", false, 15_000, R.string.add_card_desc_cashback)
        )
    ),
    TRAVEL(
        R.string.add_card_tab_travel,
        listOf(
            CardProductUi("Birbank Travel", false, 50_000, R.string.add_card_desc_travel)
        )
    ),
    PREMIUM(
        R.string.add_card_tab_premium,
        listOf(
            CardProductUi("Birbank Premium", false, 100_000, R.string.add_card_desc_premium)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardSheet(
    onDismiss: () -> Unit,
    onSelect: (LinkCardMode) -> Unit,
    onOrderFreeClick: () -> Unit = {}
) {
    val colors = BirTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.screenBackground,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            SheetHeader(onClose = onDismiss)
            Hero(onOrderFreeClick = onOrderFreeClick)
            Spacer(Modifier.height(12.dp))
            Products()
            Spacer(Modifier.height(16.dp))
            ActionList(onSelect = onSelect)
        }
    }
}

@Composable
private fun SheetHeader(onClose: () -> Unit) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.add_card_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.surface)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.add_card_close),
                tint = colors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun Hero(onOrderFreeClick: () -> Unit) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.birbank_card),
            contentDescription = null,
            modifier = Modifier
                .width(180.dp)
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Birbank Cashback",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Text(
            text = stringResource(R.string.add_card_desc_cashback),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = colors.textPrimary.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onOrderFreeClick,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier.height(36.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
        ) {
            Text(
                text = stringResource(R.string.add_card_order_free),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun Products() {
    val colors = BirTheme.colors
    var selected by remember { mutableStateOf(CardCategoryUi.DAILY) }
    Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CardCategoryUi.entries.forEach { category ->
            val isSelected = category == selected
            Text(
                text = stringResource(category.label),
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) colors.textPrimary else colors.textSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) colors.surface else Color.Transparent)
                    .clickable { selected = category }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(selected.products, key = { it.name }) { product ->
            ProductCard(product = product)
        }
    }
}

@Composable
private fun ProductCard(product: CardProductUi) {
    val colors = BirTheme.colors
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        modifier = Modifier.width(240.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.birbank_card),
                contentDescription = null,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(6.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    if (product.isFree) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.add_card_badge_free),
                            fontSize = 9.sp,
                            color = FreeBadgeText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(FreeBadgeBackground)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(
                        R.string.add_card_limit,
                        product.limit.groupThousands()
                    ),
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    color = colors.textSecondary
                )
                Text(
                    text = stringResource(product.description),
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ActionList(onSelect: (LinkCardMode) -> Unit) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(colors.surface.copy(alpha = 0.5f))
            .padding(vertical = 4.dp)
    ) {
        ActionRow(
            painter = painterResource(R.drawable.telebeplus_card),
            title = R.string.add_card_salary,
            subtitle = R.string.add_card_salary_sub,
            onClick = { onSelect(LinkCardMode.ACTIVATE_SALARY_CARD) }
        )
        ActionRow(
            painter = painterResource(R.drawable.birbank_card),
            title = R.string.add_card_activate,
            subtitle = R.string.add_card_activate_sub,
            onClick = { onSelect(LinkCardMode.ACTIVATE_BIRBANK_CARD) }
        )
        ActionRow(
            painter = painterResource(R.drawable.birbank_cart),
            title = R.string.add_card_link,
            subtitle = R.string.add_card_link_sub,
            onClick = { onSelect(LinkCardMode.LINK_CARD) }
        )
    }
}

@Composable
private fun ActionRow(
    painter: Painter,
    @StringRes title: Int,
    @StringRes subtitle: Int,
    onClick: () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = stringResource(title),
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )

            Text(
                text = stringResource(subtitle),
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun Int.groupThousands(): String =
    toString().reversed().chunked(3).joinToString(" ").reversed()
