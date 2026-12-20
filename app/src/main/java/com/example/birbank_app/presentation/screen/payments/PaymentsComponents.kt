package com.example.birbank_app.presentation.screen.payments

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.BankBins
import com.example.birbank_app.domain.model.PhoneNumber
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.components.operatorLogo
import com.example.birbank_app.presentation.screen.transfers.bankLogo
import com.example.birbank_app.presentation.theme.BirTheme

private val ScreenPadding = 16.dp

@Composable
fun PaymentsTopBar(onActionClick: (PaymentsAction) -> Unit) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(end = 8.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onActionClick(PaymentsAction.SEARCH) }) {
            Icon(Icons.Default.Search, contentDescription = "Axtarış", tint = colors.textPrimary)
        }
        IconButton(onClick = { onActionClick(PaymentsAction.HISTORY) }) {
            Icon(Icons.Default.History, contentDescription = "Tarixçə", tint = colors.textPrimary)
        }
    }
}

@Composable
fun CreateTemplateCard(onClick: () -> Unit) {
    val colors = BirTheme.colors
    Card(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .width(88.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.chip),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.pay_create_template),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
fun PaymentsSectionTitle(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = BirTheme.colors.textPrimary,
        modifier = Modifier.padding(horizontal = ScreenPadding)
    )
}

@Composable
fun TransfersCard(
    selectedType: TransferType,
    recipients: UiState<List<Recipient>>,
    onTypeSelected: (TransferType) -> Unit,
    onRecipientClick: (Recipient) -> Unit,
    onActionClick: (PaymentsAction) -> Unit
) {
    val colors = BirTheme.colors
    val selectedUi = remember(selectedType) { selectedType.toUi() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text(
                text = stringResource(R.string.pay_transfers),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                transferTypes.forEach { item ->
                    TransferTypeChip(
                        item = item,
                        selected = item.type == selectedType,
                        onClick = { onTypeSelected(item.type) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            TransferInput(
                item = selectedUi,
                onClick = { onActionClick(PaymentsAction.OPEN_TRANSFER) }
            )
            Spacer(Modifier.height(12.dp))
            RecipientsRow(
                recipients = recipients,
                onRecipientClick = onRecipientClick,
                onOwnAccountsClick = { onActionClick(PaymentsAction.TRANSFER_OWN_ACCOUNTS) }
            )
        }
    }
}

@Composable
fun TransferTypeChip(item: TransferTypeUi, selected: Boolean, onClick: () -> Unit) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) colors.chip else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (val icon = item.icon) {
            is ImageVector -> {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colors.textPrimary
                    else colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            is Painter -> {
                Image(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(
                        if (selected) colors.textPrimary
                        else colors.textSecondary
                    )
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(item.label),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.textPrimary else colors.textSecondary
        )
    }
}

@Composable
private fun TransferInput(item: TransferTypeUi, onClick: () -> Unit) {
    val colors = BirTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .border(BorderStroke(1.dp, colors.outline.copy(alpha = 0.3f)), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(item.placeholder),
            fontSize = 16.sp,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (item.type == TransferType.TO_CARD) Icons.Default.CameraAlt else Icons.Default.Search,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}

@Composable
fun RecipientItem(
    title: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    @DrawableRes logoRes: Int? = null
) {
    val colors = BirTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(shape)
                .then(
                    if (highlighted) Modifier.background(colors.chip)
                    else Modifier.border(BorderStroke(1.dp, colors.outline.copy(alpha = 0.3f)), shape)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (logoRes != null) {
                Image(
                    painter = painterResource(logoRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (highlighted) colors.brand else colors.textPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = colors.textPrimary
        )
    }
}

@Composable
fun RecipientsRow(
    recipients: UiState<List<Recipient>>,
    onRecipientClick: (Recipient) -> Unit,
    onOwnAccountsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BirTheme.colors
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "own_accounts") {
            RecipientItem(
                title = stringResource(R.string.pay_own_accounts),
                icon = Icons.Default.SwapHoriz,
                highlighted = true,
                onClick = onOwnAccountsClick
            )
        }
        when (recipients) {
            UiState.Idle, UiState.Loading -> items(count = 3) { RecipientItemSkeleton() }

            is UiState.Error -> item(key = "recipients_error") {
                Box(
                    modifier = Modifier.height(56.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = stringResource(R.string.payments_load_error),
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                }
            }
            is UiState.Success -> items(recipients.data, key = { it.id }) { recipient ->
                RecipientItem(
                    title = recipient.displayTitle(),
                    icon = if (recipient.type == TransferType.TO_CARD) Icons.Default.CreditCard
                    else Icons.Default.PhoneAndroid,
                    highlighted = false,
                    onClick = { onRecipientClick(recipient) },
                    logoRes = recipient.logoRes()
                )
            }
        }
    }
}

@Composable
private fun RecipientItemSkeleton() {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier.width(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.chip)
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.chip)
        )
    }
}

@Composable
private fun Recipient.displayTitle(): String = name ?: when (type) {
    TransferType.TO_CARD -> "${stringResource(R.string.recipient_card)}\n•${target.takeLast(4)}"
    TransferType.BY_PHONE -> phoneTitle(target)
}

private fun phoneTitle(target: String): String {
    val n = PhoneNumber.normalizePhone(target)
    if (n.length != PhoneNumber.NATIONAL_LENGTH) return target
    return "+994 ${n.take(2)}\n${n.substring(2, 5)} ${n.substring(5, 7)} ${n.substring(7, 9)}"
}

@DrawableRes
private fun Recipient.logoRes(): Int? = when (type) {
    TransferType.TO_CARD ->
        BankBins.find(target)
            ?.let { bankLogo(it.code) }
            ?.takeIf { it != R.drawable.bank }
    TransferType.BY_PHONE ->
        operatorLogo(
            PhoneNumber.operatorOf(PhoneNumber.normalizePhone(target)).ifBlank { null }
        )
}

@Composable
fun TransferMethodsList(onActionClick: (PaymentsAction) -> Unit) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        transferMethods.forEach { method ->
            PaymentRow(
                icon = method.icon,
                title = stringResource(method.title),
                onClick = { onActionClick(method.action) }
            )
        }
    }
}

@Composable
fun PaymentCategoriesList(onCategoryClick: (PaymentsCategoryType) -> Unit) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        paymentCategories.forEach { category ->
            PaymentRow(
                icon = category.icon,
                title = stringResource(category.title),
                onClick = { onCategoryClick(category.type) }
            )
        }
    }
}


@Composable
private fun PaymentRow(
    icon: Any,
    title: String,
    onClick: () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (val paymentIcon = icon) {
            is ImageVector -> {
                Icon(
                    imageVector = paymentIcon,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(26.dp)
                )
            }
            is Painter -> {
                Image(
                    painter = paymentIcon,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            }
            is Int -> {
                Image(
                    painter = painterResource(paymentIcon),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            color = colors.textPrimary
        )
    }
}
