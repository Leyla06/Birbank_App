package com.example.birbank_app.presentation.screen.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.screen.history.HistoryTypeFilter
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun HistoryTopBar(onBackClick: () -> Unit) {
    val colors = BirTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp)
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = colors.textPrimary)
        }
        Text(
            text = stringResource(R.string.history_screen_title),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun HistoryFilters(
    typeFilter: HistoryTypeFilter,
    cardFilter: String?,
    cardOptions: List<String>,
    onTypeSelected: (HistoryTypeFilter) -> Unit,
    onCardSelected: (String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(HistoryTypeFilter.entries, key = { it.name }) { filter ->
                FilterPill(
                    text = stringResource(filter.label),
                    selected = filter == typeFilter,
                    onClick = { onTypeSelected(filter) }
                )
            }
        }
        if (cardOptions.size > 1) {
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "all_cards") {
                    FilterPill(
                        text = stringResource(R.string.filter_all_cards),
                        selected = cardFilter == null,
                        onClick = { onCardSelected(null) }
                    )
                }
                items(cardOptions, key = { "card_$it" }) { last4 ->
                    FilterPill(
                        text = "• $last4",
                        selected = cardFilter == last4,
                        onClick = { onCardSelected(last4) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = BirTheme.colors
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = if (selected) colors.onBrand else colors.textPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) colors.brand else colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}