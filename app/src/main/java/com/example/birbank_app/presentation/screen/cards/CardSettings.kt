package com.example.birbank_app.presentation.screen.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.birbank_app.presentation.theme.BirTheme

fun LazyListScope.cardSettingsItems(
    isBlocked: Boolean,
    receiveTransfersEnabled: Boolean,
    onActionClick: (CardAction) -> Unit,
    onReceiveTransfersChange: (Boolean) -> Unit
) {
    item(key = "security_title") {
        SettingsTitle(R.string.security_title)
    }
    item(key = "security_card") {
        SettingsCard(
            isBlocked = isBlocked,
            actions = securityActions,
            receiveTransfersEnabled = receiveTransfersEnabled,
            onActionClick = onActionClick,
            onReceiveTransfersChange = onReceiveTransfersChange
        )
    }
    item(key = "other_title") {
        SettingsTitle(R.string.other_title)
    }
    item(key = "other_card") {
        SettingsCard(
            isBlocked = isBlocked,
            actions = otherActions,
            receiveTransfersEnabled = receiveTransfersEnabled,
            onActionClick = onActionClick,
            onReceiveTransfersChange = onReceiveTransfersChange
        )
    }
}

@Composable
private fun SettingsTitle(titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = BirTheme.colors.textPrimary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(
    isBlocked: Boolean,
    actions: List<CardActionUi>,
    receiveTransfersEnabled: Boolean,
    onActionClick: (CardAction) -> Unit,
    onReceiveTransfersChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BirTheme.colors.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            actions.forEach { item ->
                val isBlockItem =
                    item.action == CardAction.BLOCK_CARD || item.action == CardAction.UNBLOCK_CARD
                val titleRes = if (isBlockItem) {
                    if (isBlocked) R.string.unblock_card_title else R.string.block_card_title
                } else {
                    item.label
                }
                val targetAction = if (isBlockItem) {
                    if (isBlocked) CardAction.UNBLOCK_CARD else CardAction.BLOCK_CARD
                } else {
                    item.action
                }

                if (item.action == CardAction.RECEIVE_TRANSFERS) {
                    SettingsRow(
                        item = item,
                        title = stringResource(titleRes),
                        onClick = { onReceiveTransfersChange(!receiveTransfersEnabled) }
                    ) {
                        val colors = BirTheme.colors
                        Switch(
                            checked = receiveTransfersEnabled,
                            onCheckedChange = onReceiveTransfersChange,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = colors.brand,
                                checkedThumbColor = colors.onBrand
                            )
                        )
                    }
                } else {
                    SettingsRow(
                        item = item,
                        title = stringResource(titleRes),
                        onClick = { onActionClick(targetAction) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = BirTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    item: CardActionUi,
    title: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.chip),
            contentAlignment = Alignment.Center
        ) {
            Icon(item.icon, contentDescription = null, tint = colors.brand, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}