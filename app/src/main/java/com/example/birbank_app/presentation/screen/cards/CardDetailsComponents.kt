package com.example.birbank_app.presentation.screen.cards

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.presentation.components.CardBlockedBadge
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.formatMoney
import com.example.birbank_app.presentation.utils.shimmer
import com.example.birbank_app.presentation.utils.toDrawable

private val CardBackColor = Color(0xFF2B2B2E)
private val CardFieldColor = Color(0xFF3A3A3E)
private val CardLabelColor = Color(0xFF9A9AA0)

private const val CARD_WIDTH_FRACTION = 0.68f

@Composable
fun CardDetailsTopBar(
    isBalanceHidden: Boolean,
    onBackClick: () -> Unit,
    onToggleBalance: () -> Unit,
    onSendClick: () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = colors.textPrimary)
        }
        IconButton(onClick = onToggleBalance) {
            Icon(
                imageVector = if (isBalanceHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = "Balansı gizlət",
                tint = colors.textSecondary
            )
        }
        Text(
            text = "Birbank Card",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSendClick) {
            Icon(Icons.AutoMirrored.Filled.Send, "Göndər", tint = colors.textPrimary)
        }
    }
}

@Composable
fun CardBalance(balance: Double, currency: String, isHidden: Boolean) {
    Text(
        text = if (isHidden) "••••••" else balance.formatMoney(currency),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = BirTheme.colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}
@Composable
fun CardQuickActionsRow(onActionClick: (CardAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        quickActions.forEach { item ->
            QuickActionButton(
                item = item,
                onClick = { onActionClick(item.action) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
@Composable
private fun QuickActionButton(item: CardActionUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(item.icon, contentDescription = null, tint = colors.brand, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(item.label),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}

@Composable
fun FlippableCard(
    card: BankCard,
    details: CardDetails?,
    isFlipped: Boolean,
    isCvvVisible: Boolean,
    onFlip: () -> Unit,
    onRenameClick: () -> Unit,
    onCopy: (String) -> Unit,
    onToggleCvv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "cardFlip"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .fillMaxWidth(CARD_WIDTH_FRACTION)
            .aspectRatio(1.6f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFlip
            )
    ) {
        if (rotation <= 90f) {
            CardFront(card = card)
        } else {
            CardBack(
                card = card,
                details = details,
                isCvvVisible = isCvvVisible,
                onRenameClick = onRenameClick,
                onCopy = onCopy,
                onToggleCvv = onToggleCvv,
                modifier = Modifier.graphicsLayer { rotationY = 180f }
            )
        }
    }
}

@Composable
private fun CardFront(card: BankCard) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(card.design.toDrawable()),
            contentDescription = card.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        CardPill(
            text = "• ${card.maskedNumber.takeLast(4)}",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )
        CardPill(
            text = stringResource(R.string.card_details_label),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )
        if (card.isBlocked) {
            CardBlockedBadge(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun CardPill(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun CardBack(
    card: BankCard,
    details: CardDetails?,
    isCvvVisible: Boolean,
    onRenameClick: () -> Unit,
    onCopy: (String) -> Unit,
    onToggleCvv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val last4 = card.maskedNumber.takeLast(4)
    val numberDigits = details?.number?.filter(Char::isDigit)
    val numberText = numberDigits?.chunked(4)?.joinToString(" ") ?: "•••• •••• •••• $last4"
    val expiryText = details?.expiry ?: "••/••"
    val cvvText = if (isCvvVisible && details != null) details.cvv else "•••"

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackColor)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        BackField(
            label = stringResource(R.string.card_name_label),
            value = card.name,
            icon = Icons.Default.Edit,
            iconDescription = "Adı dəyiş",
            onIconClick = onRenameClick,
            valueSize = 16.sp
        )
        BackField(
            label = stringResource(R.string.card_number_label),
            value = numberText,
            icon = Icons.Default.ContentCopy,
            iconDescription = "Nömrəni kopyala",
            onIconClick = numberDigits?.let { digits -> { onCopy(digits) } }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            BackField(
                label = stringResource(R.string.card_expiry_label),
                value = expiryText,
                icon = Icons.Default.ContentCopy,
                iconDescription = "Müddəti kopyala",
                onIconClick = details?.expiry?.let { expiry -> { onCopy(expiry) } },
                modifier = Modifier.weight(1f)
            )
            CvvField(
                cvvText = cvvText,
                isVisible = isCvvVisible,
                enabled = details != null,
                onToggle = onToggleCvv
            )
        }
    }
}

@Composable
private fun BackField(
    label: String,
    value: String,
    icon: ImageVector,
    iconDescription: String,
    onIconClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    valueSize: TextUnit = 15.sp
) {
    Column(modifier = modifier) {
        Text(text = label, fontSize = 10.sp, color = CardLabelColor)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                fontSize = valueSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = { onIconClick?.invoke() },
                enabled = onIconClick != null,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(icon, iconDescription, tint = CardLabelColor, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun CvvField(cvvText: String, isVisible: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    Column {
        Text(text = stringResource(R.string.card_cvv_label), fontSize = 10.sp, color = CardLabelColor)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = cvvText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardFieldColor)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
            IconButton(onClick = onToggle, enabled = enabled, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "CVV göstər",
                    tint = CardLabelColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CardPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth(CARD_WIDTH_FRACTION)
            .aspectRatio(1.6f)
            .clip(RoundedCornerShape(16.dp))
            .shimmer()
    )
}

@Composable
fun RenameCardDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = BirTheme.colors
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_title)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(30) },
                singleLine = true,
                label = { Text(stringResource(R.string.rename_hint)) }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.textButtonColors(contentColor = colors.brand)
            ) { Text(stringResource(R.string.rename_save)) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.textSecondary)
            ) { Text(stringResource(R.string.rename_cancel)) }
        }
    )
}