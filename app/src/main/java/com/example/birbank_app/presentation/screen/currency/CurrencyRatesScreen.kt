package com.example.birbank_app.presentation.screen.currency

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.CurrencyInfo
import com.example.birbank_app.presentation.theme.BirTheme
import java.util.Locale

@Composable
fun CurrencyRatesRoute(
    onBackClick: () -> Unit,
    onExchangeOfficesClick: () -> Unit,
    viewModel: CurrencyRatesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.ratesState) {
        when (val errorState = state.ratesState) {
            is UiState.Error -> {
                Toast.makeText(context, errorState.message, Toast.LENGTH_SHORT).show()
            }
            else -> Unit
        }
    }
    CurrencyRatesScreen(
        state = state,
        onBackClick = onBackClick,
        onTabSelected = viewModel::onTabSelected,
        onToggleSeeAll = viewModel::onToggleSeeAll,
        onAmountChanged = viewModel::onAmountChanged,
        onSwapCurrencies = viewModel::onSwapCurrencies,
        onOpenCurrencyPicker = viewModel::onOpenCurrencyPicker,
        onDismissCurrencyPicker = viewModel::onDismissCurrencyPicker,
        onCurrencySelected = viewModel::onCurrencySelected,
        onExchangeOfficesClick = onExchangeOfficesClick
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyRatesScreen(
    state: CurrencyRatesUiState,
    onBackClick: () -> Unit,
    onTabSelected: (RateTab) -> Unit,
    onToggleSeeAll: () -> Unit,
    onAmountChanged: (String) -> Unit,
    onSwapCurrencies: () -> Unit,
    onOpenCurrencyPicker: (ConverterSide) -> Unit,
    onDismissCurrencyPicker: () -> Unit,
    onCurrencySelected: (CurrencyOption) -> Unit,
    onExchangeOfficesClick: () -> Unit
) {
    val colors = BirTheme.colors
    val scrollState = rememberScrollState()
    val visibleRates = if (state.selectedTab == RateTab.BRANCHES_AND_ATMS && !state.isExpanded) {
        state.rates.take(3)
    } else {
        state.rates
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = stringResource(id = R.string.currency_rates_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RateTab.entries.forEach { tab ->
                    val selected = state.selectedTab == tab
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (selected) colors.brand else colors.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onTabSelected(tab) }
                    ) {
                        Text(
                            text = stringResource(id = tab.titleRes),
                            color = if (selected) colors.onBrand else colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.date,
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                if (state.selectedTab == RateTab.BRANCHES_AND_ATMS) {
                    Text(
                        text = stringResource(id = R.string.bank_buys),
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.width(84.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.bank_sells),
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.width(84.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            visibleRates.forEachIndexed { index, item ->
                CurrencyRateRow(
                    item = item,
                    showBuySell = state.selectedTab == RateTab.BRANCHES_AND_ATMS
                )
                if (index < visibleRates.lastIndex) {
                    HorizontalDivider(color = colors.surface, thickness = 1.dp)
                }
            }
            if (state.selectedTab == RateTab.BRANCHES_AND_ATMS && state.rates.size > 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleSeeAll() }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            id = if (state.isExpanded) R.string.see_less else R.string.see_all
                        ),
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (state.isExpanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(id = R.string.currency_rates_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ConverterValueCard(
                    label = stringResource(id = R.string.i_have),
                    symbol = state.fromCurrency.symbol,
                    modifier = Modifier.weight(1f)
                ) {
                    BasicTextField(
                        value = state.amountInput,
                        onValueChange = onAmountChanged,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = TextStyle(
                            color = colors.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        cursorBrush = SolidColor(colors.brand)
                    )
                }
                ConverterValueCard(
                    label = stringResource(id = R.string.i_will_get),
                    symbol = state.toCurrency.symbol,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = state.convertedResult,
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CurrencySelectorBox(
                    currency = state.fromCurrency,
                    onClick = { onOpenCurrencyPicker(ConverterSide.FROM) },
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSwapCurrencies() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                CurrencySelectorBox(
                    currency = state.toCurrency,
                    onClick = { onOpenCurrencyPicker(ConverterSide.TO) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.rates_disclaimer),
                color = colors.textSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onExchangeOfficesClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.exchange_offices),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.screenBackground.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.brand)
            }
        }
        if (state.activePickerSide != null) {
            val selectedCode = if (state.activePickerSide == ConverterSide.FROM) {
                state.fromCurrency.code
            } else {
                state.toCurrency.code
            }
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

            ModalBottomSheet(
                onDismissRequest = onDismissCurrencyPicker,
                sheetState = sheetState,
                containerColor = colors.screenBackground
            ) {
                ChooseCurrencySheetContent(
                    currencies = state.availableCurrencies,
                    selectedCode = selectedCode,
                    onSelect = onCurrencySelected
                )
            }
        }
    }
}

@Composable
private fun CurrencyRateRow(
    item: CurrencyInfo,
    showBuySell: Boolean
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.symbol,
            color = colors.brand,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(34.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${item.unit} ${item.code}",
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = item.name,
                color = colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showBuySell) {
            Text(
                text = String.format(Locale.US, "%.4f", item.bankBuys),
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(84.dp)
            )
            Text(
                text = String.format(Locale.US, "%.4f", item.bankSells),
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(84.dp)
            )
        } else {
            Text(
                text = String.format(Locale.US, "%.4f", item.centralBankRate),
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ConverterValueCard(
    label: String,
    symbol: String,
    modifier: Modifier = Modifier,
    valueContent: @Composable () -> Unit
) {
    val colors = BirTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                color = colors.textSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    valueContent()
                }
                Text(
                    text = symbol,
                    color = colors.brand,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun CurrencySelectorBox(
    currency: CurrencyOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BirTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(id = R.string.currency_label),
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = currency.code,
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
private fun ChooseCurrencySheetContent(
    currencies: List<CurrencyOption>,
    selectedCode: String,
    onSelect: (CurrencyOption) -> Unit
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(id = R.string.choose_currency),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(currencies, key = { it.code }) { option ->
                val isSelected = option.code == selectedCode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.symbol,
                            color = colors.brand,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.code,
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = option.name,
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelect(option) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = colors.brand,
                            unselectedColor = colors.brand
                        )
                    )
                }
            }
        }
    }
}