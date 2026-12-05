package com.example.birbank_app.presentation.screen.partners

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.BenefitCategory
import com.example.birbank_app.domain.model.BenefitCategoryIcon
import com.example.birbank_app.domain.model.Partner
import com.example.birbank_app.presentation.screen.benefits.toUi
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.shimmer

@Composable
fun PartnersRoute(
    onBackClick: () -> Unit,
    viewModel: PartnersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PartnersScreen(
        state = state,
        onBackClick = onBackClick,
        onQueryChange = viewModel::onQueryChange,
        onCategoryClick = viewModel::onCategoryClick,
        onRetry = viewModel::onRetry
    )
}

@Composable
fun PartnersScreen(
    state: PartnersUiState,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCategoryClick: (BenefitCategoryIcon) -> Unit,
    onRetry: () -> Unit
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
    ) {
        PartnersTopBar(onBackClick = onBackClick)
        SearchField(query = state.query, onQueryChange = onQueryChange)
        Spacer(Modifier.height(12.dp))
        when (val catalog = state.catalog) {
            UiState.Idle, UiState.Loading -> PartnersSkeleton()
            is UiState.Error -> PartnersMessage(
                text = stringResource(catalog.message),
                actionText = stringResource(R.string.benefits_retry),
                onAction = onRetry
            )
            is UiState.Success -> {
                CategoryChips(
                    categories = state.chips,
                    selected = state.selectedCategory,
                    onClick = onCategoryClick
                )
                val partners = state.partners
                if (partners.isEmpty()) {
                    PartnersMessage(text = stringResource(R.string.partners_empty))
                } else {
                    PartnersGrid(partners = partners)
                }
            }
        }
    }
}

@Composable
private fun PartnersTopBar(onBackClick: () -> Unit) {
    val colors = BirTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp)
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = colors.textPrimary
            )
        }
        Text(
            text = stringResource(R.string.partners_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val colors = BirTheme.colors
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(color = colors.textPrimary, fontSize = 18.sp),
        cursorBrush = SolidColor(colors.brand),
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = colors.textSecondary
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.partners_search),
                            fontSize = 18.sp,
                            color = colors.textSecondary
                        )
                    }
                    innerTextField()
                }
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun CategoryChips(
    categories: List<BenefitCategory>,
    selected: BenefitCategoryIcon?,
    onClick: (BenefitCategoryIcon) -> Unit
) {
    val colors = BirTheme.colors
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }) { category ->
            val iconUi = category.icon.toUi()
            val isSelected = category.icon == selected
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) colors.brand.copy(alpha = 0.12f) else colors.surface
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) colors.brand else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onClick(category.icon) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = iconUi.icon,
                    contentDescription = null,
                    tint = iconUi.tint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = category.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PartnersGrid(partners: List<Partner>) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(partners, key = { it.id }) { partner -> PartnerCard(partner) }
    }
}

@Composable
private fun PartnerCard(partner: Partner) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 224.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .padding(16.dp)
    ) {
        PartnerLogo(partner)
        Spacer(Modifier.height(14.dp))
        Text(
            text = partner.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (partner.cashbackText != null) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                DiamondIcon()
                Spacer(Modifier.width(8.dp))
                Text(
                    text = partner.cashbackText,
                    fontSize = 14.sp,
                    color = colors.textPrimary
                )
            }
        }
        if (partner.installmentMonths > 0) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PercentDot()
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.partners_installment, partner.installmentMonths),
                    fontSize = 14.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PartnerLogo(partner: Partner) {
    val colors = BirTheme.colors
    Box(modifier = Modifier.size(56.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.chip),
            contentAlignment = Alignment.Center
        ) {
            if (partner.logoUrl.isNotBlank()) {
                AsyncImage(
                    model = partner.logoUrl,
                    contentDescription = partner.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = partner.name.take(1).uppercase(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
            }
        }
        if (partner.hasBarcode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 4.dp)
                    .clip(RoundedCornerShape(topStart = 10.dp, bottomEnd = 4.dp))
                    .background(colors.surface)
                    .padding(start = 6.dp, top = 5.dp, end = 2.dp, bottom = 0.dp)
            ) {
                BarcodeIcon(color = colors.textPrimary)
            }
        }
    }
}

private val BarcodeBars = listOf(2, 1, 3, 1, 2, 1, 1, 3, 1, 2, 1, 3)

@Composable
private fun BarcodeIcon(color: Color) {
    Canvas(modifier = Modifier.size(width = 22.dp, height = 16.dp)) {
        val unit = size.width / (BarcodeBars.sum() + BarcodeBars.size)
        var x = 0f
        BarcodeBars.forEach { bars ->
            drawRect(
                color = color,
                topLeft = Offset(x, 0f),
                size = Size(unit * bars, size.height)
            )
            x += unit * bars + unit
        }
    }
}

@Composable
private fun DiamondIcon() {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.5f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.5f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF00B8D9), Color(0xFF6C5CE7), Color(0xFFE84393)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
    }
}

@Composable
private fun PercentDot() {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(Color(0xFFE53935)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "%",
            fontSize = 9.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun PartnersSkeleton() {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
        modifier = Modifier.fillMaxSize()
    ) {
        items(List(6) { it }, key = { it }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(224.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmer()
            )
        }
    }
}

@Composable
private fun PartnersMessage(
    text: String,
    actionText: String? = null,
    onAction: () -> Unit = {}
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = colors.textSecondary
        )
        if (actionText != null) {
            TextButton(onClick = onAction) {
                Text(text = actionText, color = colors.brand)
            }
        }
    }
}