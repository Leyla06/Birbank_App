package com.example.birbank_app.presentation.screen.transfers

import androidx.annotation.StringRes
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.presentation.screen.payments.PaymentsSectionTitle
import com.example.birbank_app.presentation.theme.BirTheme

fun LazyListScope.contactsSection(
    state: UiState<List<Contact>>,
    contacts: List<Contact>,
    hasPermission: Boolean,
    onContactClick: (Contact) -> Unit,
    onRequestPermission: () -> Unit
) {
    item(key = "contacts_title") {
        Column {
            PaymentsSectionTitle(R.string.transfer_all_contacts)
            Spacer(Modifier.height(8.dp))
        }
    }
    when {
        !hasPermission -> item(key = "contacts_permission") {
            ContactsMessage(
                message = R.string.contacts_permission_needed,
                actionLabel = R.string.contacts_permission_grant,
                onAction = onRequestPermission
            )
        }

        state is UiState.Error -> item(key = "contacts_error") {
            ContactsMessage(message = state.message)
        }

        state is UiState.Idle || state is UiState.Loading -> item(key = "contacts_loading") {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BirTheme.colors.brand)
            }
        }

        contacts.isEmpty() -> item(key = "contacts_empty") {
            ContactsMessage(message = R.string.contacts_empty)
        }

        else -> items(contacts, key = { "${it.id}_${it.phone}" }) { contact ->
            ContactRow(contact = contact, onClick = { onContactClick(contact) })
        }
    }
}

@Composable
private fun ContactsMessage(
    @StringRes message: Int,
    @StringRes actionLabel: Int? = null,
    onAction: () -> Unit = {}
) {
    val colors = BirTheme.colors
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(stringResource(message), fontSize = 15.sp, color = colors.textSecondary)
        if (actionLabel != null) {
            TextButton(onClick = onAction) {
                Text(stringResource(actionLabel), color = colors.link)
            }
        }
    }
}

@Composable
fun ContactRow(contact: Contact, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape).background(colors.chip),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.initials(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = contact.name.ifBlank { contact.phone },
                fontSize = 18.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = contact.phone, fontSize = 15.sp, color = colors.textSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}

private fun Contact.initials(): String {
    val letters = name.split(" ")
        .filter { it.isNotBlank() && it.first().isLetter() }
        .take(2)
        .map { it.first().uppercaseChar() }
    return if (letters.isEmpty()) "+" else letters.joinToString(" ")
}