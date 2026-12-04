package com.example.birbank_app.presentation.screen.home

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.theme.BirTheme

private data class Story(val title: String, val imageRes: Int)

@Composable
fun HomeTopBar(
    onProfileClick: () -> Unit = {}
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.person_round),
            contentDescription = "Profil",
            modifier = Modifier
                .size(32.dp)
                .clickable(onClick = onProfileClick),
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            painter = painterResource(id = R.drawable.eye),
            contentDescription = "Göz",
            tint = colors.textSecondary,
            modifier = Modifier.size(22.dp)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(colors.surface)
                .clickable { }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.home_search),
                color = colors.textSecondary,
                fontSize = 14.sp
            )
        }
        IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Bildiriş",
                tint = colors.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
            Icon(
                painter = painterResource(id = R.drawable.message),
                contentDescription = "Mesaj",
                tint = colors.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun HomeStories() {
    val colors = BirTheme.colors
    val stories = listOf(
        Story(stringResource(R.string.for_teachers), R.drawable.teacher),
        Story(stringResource(R.string.for_investors), R.drawable.investor),
        Story(stringResource(R.string.storyway), R.drawable.pathjpg),
        Story(stringResource(R.string.for_neftci), R.drawable.neftci),
        Story(stringResource(R.string.trendyol), R.drawable.trendyol)
    )
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 0.dp)
    ) {
        items(stories) { story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { }
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .border(1.5.dp, colors.brand.copy(alpha = 0.3f), CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(colors.chip),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = story.imageRes),
                        contentDescription = story.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = story.title,
                    color = colors.textPrimary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

@Composable
fun EdvChip(text: String? = null, onClick: () -> Unit = {}) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.edvicon),
            contentDescription = null,
            tint = colors.link,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text ?: stringResource(R.string.home_edv),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}

@Composable
fun CashbackChip(onClick: () -> Unit = {}) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.birbonus),
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "0.0",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}

enum class HomeQuickAction { TRANSFERS, PAYMENTS, HISTORY }

data class HomeQuickActionUi(
    val action: HomeQuickAction,
    @StringRes val label: Int,
    val icon: ImageVector
)

fun HomeQuickAction.toUi(): HomeQuickActionUi = when (this) {
    HomeQuickAction.TRANSFERS -> HomeQuickActionUi(this, R.string.home_quick_transfers, Icons.Default.Payments)
    HomeQuickAction.PAYMENTS -> HomeQuickActionUi(this, R.string.home_quick_payments, Icons.Default.AccountBalanceWallet)
    HomeQuickAction.HISTORY -> HomeQuickActionUi(this, R.string.home_quick_history, Icons.Default.History)
}

val homeQuickActions: List<HomeQuickActionUi> = HomeQuickAction.entries.map { it.toUi() }

@Composable
fun HomeQuickActionsRow(onActionClick: (HomeQuickAction) -> Unit) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        homeQuickActions.forEach { item ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .clickable { onActionClick(item.action) }
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(item.label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun HomeSectionHeader(
    @StringRes title: Int,
    onAddClick: (() -> Unit)? = null,
    addDescription: String? = null
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary
        )
        if (onAddClick != null) {
            IconButton(onClick = onAddClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = addDescription,
                    tint = colors.brand,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun WelcomeSection(
    onAddCardClick: () -> Unit,
    onOrderCardClick: () -> Unit,
    onMissingProductsClick: () -> Unit = {}
) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_welcome),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            lineHeight = 34.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        WelcomeRow(
            title = stringResource(R.string.home_add_card_title),
            subtitle = stringResource(R.string.home_add_card_sub),
            accent = colors.brand,
            onClick = onAddCardClick
        )
        Spacer(modifier = Modifier.height(20.dp))
        WelcomeRow(
            title = stringResource(R.string.home_order_card_title),
            subtitle = stringResource(R.string.home_order_card_sub),
            accent = colors.textSecondary,
            onClick = onOrderCardClick
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onMissingProductsClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = colors.link,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.home_missing_products),
                color = colors.link,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
private fun WelcomeRow(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = colors.textSecondary,
                fontSize = 13.sp,
                lineHeight = 17.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.55f))))
        )
    }
}