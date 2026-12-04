package com.example.birbank_app.presentation.screen.transfers

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.PhoneTransferMethod
import com.example.birbank_app.presentation.screen.payments.TransferMethod

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferMethodSheet(
    contact: Contact,
    onDismiss: () -> Unit,
    onMethodSelected: (PhoneTransferMethod) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                stringResource(R.string.where_money_sent),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.recipient_format, contact.name.ifBlank { contact.phone }))
            Spacer(Modifier.height(16.dp))
            MethodRow("m10", R.drawable.ic_m10) { onMethodSelected(PhoneTransferMethod.M10) }
            MethodRow("Birbank", R.drawable.birbanklogo) { onMethodSelected(PhoneTransferMethod.BIRBANK) }
        }
    }
}

@Composable
private fun MethodRow(title: String, @DrawableRes icon: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = title,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(Modifier.width(16.dp))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        RadioButton(selected = false, onClick = onClick)
    }
}