package com.example.birbank_app.presentation.screen.transfers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.PhoneTransferMethod
import com.example.birbank_app.presentation.theme.BirTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactTransferSheet(
    contact: Contact,
    onDismiss: () -> Unit,
    onMethodSelected: (PhoneTransferMethod) -> Unit
) {
    val colors = BirTheme.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface) {
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.transfer_send_where),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.transfer_recipient_format,
                    contact.name.ifBlank { contact.phone }
                ),
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(16.dp))
            PhoneTransferMethod.entries.forEach { method ->
                MethodRow(method = method, onClick = { onMethodSelected(method) })
            }
        }
    }
}

@Composable
private fun MethodRow(method: PhoneTransferMethod, onClick: () -> Unit) {
    val colors = BirTheme.colors
    val (title, badge, badgeColor) = when (method) {
        PhoneTransferMethod.M10 ->
            Triple(stringResource(R.string.pay_opt_m10), "m10", Color(0xFF63DCC9))
        PhoneTransferMethod.BIRBANK ->
            Triple(stringResource(R.string.transfer_method_birbank), "B", colors.brand)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Text(badge, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 20.sp,
            color = colors.textPrimary
        )
        RadioButton(
            selected = false,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(unselectedColor = colors.outline)
        )
    }
}