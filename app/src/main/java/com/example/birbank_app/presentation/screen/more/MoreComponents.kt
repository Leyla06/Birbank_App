package com.example.birbank_app.presentation.screen.more

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.screen.more.BankProductType
import com.example.birbank_app.presentation.theme.BirTheme

private val ScreenPadding = 16.dp

@Composable
fun MoreTopBar(collapsed: Boolean) {
    val colors = BirTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        AnimatedVisibility(
            visible = collapsed,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = stringResource(R.string.more_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
        AnimatedVisibility(
            visible = !collapsed,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {  }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Bildiriş",
                        tint = colors.brand
                    )
                }
                IconButton(onClick = { }) {
                    Icon(
                        painter = painterResource(R.drawable.message),
                        contentDescription = "Mesaj",
                        modifier = Modifier.size(22.dp),
                        tint = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun MoreTitle() {
    Text(
        text = stringResource(R.string.more_title),
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = BirTheme.colors.textPrimary,
        modifier = Modifier.padding(horizontal = ScreenPadding)
    )
}

@Composable
fun MoreSectionLabel(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        color = BirTheme.colors.textSecondary,
        modifier = Modifier.padding(horizontal = ScreenPadding)
    )
}

@Composable
fun MoreSectionTitle(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = BirTheme.colors.textPrimary,
        modifier = Modifier.padding(horizontal = ScreenPadding)
    )
}

@Composable
fun BranchesCard(onActionClick: (MoreAction) -> Unit) {
    val colors = BirTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
            MoreRow(
                icon = Icons.Default.AccountBalance,
                title = stringResource(R.string.more_all_branches),
                iconBackground = colors.chip,
                onClick = { onActionClick(MoreAction.ALL_BRANCHES) }
            )
            MoreRow(
                icon = Icons.Default.LocalAtm,
                title = stringResource(R.string.more_all_atms),
                iconBackground = colors.chip,
                onClick = { onActionClick(MoreAction.ALL_ATMS) }
            )
            MoreRow(
                icon = Icons.Default.PointOfSale,
                title = stringResource(R.string.more_all_terminals),
                iconBackground = colors.chip,
                onClick = { onActionClick(MoreAction.ALL_TERMINALS) }
            )
            Button(
                onClick = { onActionClick(MoreAction.ONLINE_QUEUE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.chip,
                    contentColor = colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.more_online_queue),
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun ExchangeMoneyRow(onClick: () -> Unit) {
    val colors = BirTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        MoreRow(
            icon = Icons.Default.CurrencyExchange,
            title = stringResource(R.string.more_exchange_money),
            iconBackground = colors.chip,
            onClick = onClick,
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
        )
    }
}

@Composable
fun OrderProductsSection(
    selectedTab: BankProductType,
    onTabSelected: (BankProductType) -> Unit,
    onProductClick: (BankProductType) -> Unit
) {
    val colors = BirTheme.colors
    val tabs = productTabs
    val selectedIndex = selectedTab.ordinal
    val pagerState = rememberPagerState(initialPage = selectedIndex, pageCount = { tabs.size })
    val tabsState = rememberLazyListState()
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page -> onTabSelected(tabs[page].type) }
    }
    LaunchedEffect(selectedTab) {
        if (pagerState.currentPage != selectedIndex) {
            pagerState.animateScrollToPage(selectedIndex)
        }
        tabsState.animateScrollToItem(selectedIndex)
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        MoreSectionTitle(R.string.more_order_products)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            state = tabsState,
            contentPadding = PaddingValues(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(tabs, key = { _, tab -> tab.type.name }) { _, tab ->
                val selected = tab.type == selectedTab
                Text(
                    text = stringResource(tab.label),
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) colors.textPrimary else colors.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (selected) colors.surface else Color.Transparent)
                        .clickable { onTabSelected(tab.type) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(start = ScreenPadding, end = 40.dp),
            pageSpacing = 10.dp,
            key = { tabs[it].type.name },
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            ProductCard(tab = tabs[page], onClick = { onProductClick(tabs[page].type) })
        }
    }
}


@Composable
private fun ProductCard(
    tab: ProductTabUi,
    onClick: () -> Unit
) {
    val colors = BirTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = BorderStroke(
            1.dp,
            colors.outline.copy(alpha = 0.3f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(0.65f)
            ) {
                Text(
                    text = stringResource(tab.title),
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    maxLines = 2,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                tab.bullets.forEach { bullet ->
                    Text(
                        text = "•  ${stringResource(bullet)}",
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = colors.textPrimary
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colors.brand,
                                colors.brand.copy(alpha = 0.35f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
fun MoreServicesList(onActionClick: (MoreAction) -> Unit) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        MoreRow(
            icon = Icons.Default.Description,
            title = stringResource(R.string.more_svc_docs),
            subtitle = stringResource(R.string.more_svc_docs_sub),
            iconBackground = colors.surface,
            onClick = { onActionClick(MoreAction.DOCUMENTS_DELIVERY) }
        )
        MoreRow(
            icon = Icons.Default.Gavel,
            title = stringResource(R.string.more_svc_poa),
            subtitle = stringResource(R.string.more_svc_poa_sub),
            iconBackground = colors.surface,
            onClick = { onActionClick(MoreAction.POWERS_OF_ATTORNEY) }
        )
        MoreRow(
            icon = Icons.Default.Shield,
            title = stringResource(R.string.more_svc_insurance),
            iconBackground = colors.surface,
            onClick = { onActionClick(MoreAction.INSURANCE) }
        )
        MoreRow(
            icon = R.drawable.ninja,
            title = stringResource(R.string.more_svc_ninja),
            iconBackground = colors.surface,
            onClick = { onActionClick(MoreAction.NINJA) }
        )
        MoreRow(
            icon = Icons.Default.Settings,
            title = stringResource(R.string.more_svc_settings),
            iconBackground = colors.surface,
            onClick = { onActionClick(MoreAction.SETTINGS) }
        )
    }
}

@Composable
private fun MoreRow(
    icon: Any,
    title: String,
    iconBackground: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val colors = BirTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            when (val icon = icon) {
                is ImageVector -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(24.dp)
                )

                is Int -> Icon(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = colors.textSecondary
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}