package com.example.birbank_app.presentation.screen.transfers

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BankBins
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.TransferCurrency
import com.example.birbank_app.domain.model.TransferPurpose
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.components.BankCardThumb
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.formatMoney

@Composable
fun TransferTargetRow(target: String, type: TransferType, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    val bank = if (type == TransferType.TO_CARD) BankBins.find(target) else null
    val title = if (type == TransferType.TO_CARD) "• ${target.takeLast(4)}" else target
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (bank != null) {
            Image(
                painter = painterResource(bankLogo(bank.code)),
                contentDescription = bank.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CreditCard,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = title, fontSize = 18.sp, color = colors.textPrimary)
            if (bank != null) {
                Text(text = bank.name, fontSize = 14.sp, color = colors.textSecondary)
            }
        }
    }
}

@Composable
fun AmountInput(
    amountText: String,
    onAmountChange: (String) -> Unit,
    currency: TransferCurrency,
    onCurrencySelected: (TransferCurrency) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val colors = BirTheme.colors
    val amountStyle = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicTextField(
            value = amountText,
            onValueChange = onAmountChange,
            singleLine = true,
            textStyle = amountStyle,
            cursorBrush = SolidColor(colors.brand),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .widthIn(min = 24.dp)
                .focusRequester(focusRequester),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (amountText.isEmpty()) Text(text = "0", style = amountStyle)
                    inner()
                }
            }
        )
        CurrencyChip(currency = currency, onSelected = onCurrencySelected)
    }
}

@Composable
private fun CurrencyChip(currency: TransferCurrency, onSelected: (TransferCurrency) -> Unit) {
    val colors = BirTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(colors.surface)
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currency.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = colors.textPrimary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            TransferCurrency.entries.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.name) },
                    onClick = {
                        onSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun QuickAmountChips(onAdd: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(10, 20, 50).forEach { value ->
            Text(
                text = "+ $value",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(colors.surface)
                    .clickable { onAdd(value) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            )
        }
    }
}

@Composable
fun PurposeChip(
    purpose: TransferPurpose,
    onSelected: (TransferPurpose) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BirTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(colors.surface)
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.transfer_purpose),
                fontSize = 14.sp,
                color = colors.textSecondary
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(purpose.toUi().label),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = colors.textPrimary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            transferPurposes.forEach { item ->
                DropdownMenuItem(
                    text = { Text(stringResource(item.label)) },
                    onClick = {
                        onSelected(item.type)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun TransferBottomBar(
    cards: List<BankCard>,
    selectedCard: BankCard?,
    onCardSelected: (String) -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BirTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val canSwitch = cards.size > 1

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canSwitch) { expanded = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                BankCardThumb(last4 = selectedCard?.maskedNumber?.takeLast(4).orEmpty())
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedCard?.name.orEmpty(),
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = selectedCard?.let { it.balance.formatMoney(it.currency) }.orEmpty(),
                        fontSize = 16.sp,
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                }
                if (canSwitch) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = colors.textSecondary)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                cards.forEach { card ->
                    DropdownMenuItem(
                        text = {
                            Text("${card.name} •${card.maskedNumber.takeLast(4)}  ${card.balance.formatMoney(card.currency)}")
                        },
                        onClick = {
                            onCardSelected(card.id)
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Button(
            onClick = onContinueClick,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier
                .widthIn(min = 110.dp)
                .height(46.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colors.onBrand
                )
            } else {
                Text(
                    text = stringResource(R.string.transfer_continue),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}