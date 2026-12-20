package com.example.birbank_app.presentation.screen.transfers

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.domain.model.BankBins
import com.example.birbank_app.domain.model.BankInfo
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.PhoneNumber.normalizePhone
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.domain.usecase.GetContactsUseCase
import com.example.birbank_app.domain.usecase.ObserveRecipientsUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private const val CARD_LENGTH = 16
private const val PHONE_MIN = 9
private const val PHONE_MAX = 12
private const val INPUT_MAX = 30

data class TransferRecipientUiState(
    val selectedType: TransferType = TransferType.TO_CARD,
    val input: String = "",
    val recipients: UiState<List<Recipient>> = UiState.Idle,
    val contacts: UiState<List<Contact>> = UiState.Idle,
    val selectedContact: Contact? = null
) {
    val isInputValid: Boolean
        get() = when (selectedType) {
            TransferType.TO_CARD -> input.length == CARD_LENGTH
            TransferType.BY_PHONE ->
                input.none { it.isLetter() } && normalizePhone(input).length in PHONE_MIN..PHONE_MAX
        }
    val target: String
        get() = if (selectedType == TransferType.TO_CARD) input else normalizePhone(input)

    val bank: BankInfo?
        get() = if (selectedType == TransferType.TO_CARD) BankBins.find(input) else null
    val filteredContacts: List<Contact>
        get() {
            val all = contacts.dataOrNull.orEmpty()
            val query = input.trim()
            if (selectedType != TransferType.BY_PHONE || query.isEmpty()) return all
            val digits = query.filter(Char::isDigit)
            return all.filter { contact ->
                contact.name.contains(query, ignoreCase = true) ||
                        (digits.isNotEmpty() && contact.phone.filter(Char::isDigit).contains(digits))
            }
        }
}

@HiltViewModel
class TransferRecipientViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeRecipients: ObserveRecipientsUseCase,
    private val getContacts: GetContactsUseCase
) : BaseViewModel<TransferRecipientUiState>(TransferRecipientUiState()) {
    private val phone: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    init {
        loadRecipients()
    }
    fun loadRecipients() {
        execute<List<Recipient>>(
            reduce = { copy(recipients = it) }
        ) {
            observeRecipients(phone).first()
        }
    }
    fun loadContacts() {
        val current = currentState.contacts
        if (current !is UiState.Idle && current !is UiState.Error) return
        execute<List<Contact>>(
            reduce = { copy(contacts = it) }
        ) {
            getContacts()
        }
    }
    fun onTypeSelected(type: TransferType) =
        updateState { it.copy(selectedType = type, input = "") }
    fun onInputChange(raw: String) = updateState { state ->
        val value = when (state.selectedType) {
            TransferType.TO_CARD -> raw.filter(Char::isDigit).take(CARD_LENGTH)
            TransferType.BY_PHONE -> raw.take(INPUT_MAX)
        }
        state.copy(input = value)
    }
    fun onContactClick(contact: Contact) = updateState { it.copy(selectedContact = contact) }
    fun onSheetDismiss() = updateState { it.copy(selectedContact = null) }
}