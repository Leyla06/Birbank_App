package com.example.birbank_app.presentation.screen.transfers

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.BankInfo
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.screen.payments.PaymentsSectionTitle
import com.example.birbank_app.presentation.screen.payments.RecipientsRow
import com.example.birbank_app.presentation.screen.payments.TransferTypeUi
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun TransferTopBar(
    @StringRes title: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    backInCircle: Boolean = false,
    showInfo: Boolean = false,
    onInfoClick: () -> Unit = {},
) {
    val colors = BirTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .then(
                    if (backInCircle) Modifier.size(36.dp).background(colors.surface, CircleShape)
                    else Modifier
                )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                tint = colors.textPrimary
            )
        }
        Text(
            text = stringResource(title),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.Center)
        )
        if (showInfo) {
            IconButton(onClick = onInfoClick, modifier = Modifier.align(Alignment.CenterEnd)) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Məlumat",
                    tint = colors.textPrimary
                )
            }
        }
    }
}

@Composable
fun TransferRecipientInput(
    value: String,
    onValueChange: (String) -> Unit,
    type: TransferTypeUi,
    focusRequester: FocusRequester,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    bank: BankInfo? = null
) {
    val colors = BirTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .border(BorderStroke(1.dp, colors.outline.copy(alpha = 0.3f)), shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (bank != null) {
            Image(
                painter = painterResource(bankLogo(bank.code)),
                contentDescription = bank.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.brand),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(fontSize = 18.sp, color = colors.textPrimary),
            cursorBrush = SolidColor(colors.brand),
            visualTransformation =
                if (type.type == TransferType.TO_CARD) CardNumberTransformation
                else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (type.type == TransferType.TO_CARD) KeyboardType.Number else KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(type.placeholder),
                            fontSize = 18.sp,
                            color = colors.textSecondary
                        )
                    }
                    inner()
                }
            }
        )
        Icon(
            imageVector = if (type.type == TransferType.TO_CARD) Icons.Default.CameraAlt else Icons.Default.Search,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}

private object CardNumberTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = buildString {
            text.text.forEachIndexed { i, c ->
                if (i > 0 && i % 4 == 0) append(' ')
                append(c)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + (offset - 1).coerceAtLeast(0) / 4

            override fun transformedToOriginal(offset: Int): Int = offset - offset / 5
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

@Composable
fun FrequentRecipientsSection(
    recipients: UiState<List<Recipient>>,
    onRecipientClick: (Recipient) -> Unit,
    onOwnAccountsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BirTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(vertical = 16.dp)
    ) {
        PaymentsSectionTitle(R.string.transfer_frequent_recipients)
        Spacer(Modifier.height(12.dp))
        RecipientsRow(
            recipients = recipients,
            onRecipientClick = onRecipientClick,
            onOwnAccountsClick = onOwnAccountsClick
        )
    }
}