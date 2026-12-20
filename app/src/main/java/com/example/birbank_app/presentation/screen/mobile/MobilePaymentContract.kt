package com.example.birbank_app.presentation.screen.mobile

import com.example.birbank_app.core.DemoConfig
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.MobileLastPayment
import com.example.birbank_app.domain.model.MobilePaymentCatalog
import com.example.birbank_app.domain.model.PhoneNumber.normalizePhone

enum class MobileStep {
    SELECTION,
    MANUAL_INPUT
}

data class MobileContactGroup(
    val header: String,
    val contacts: List<Contact>
)

data class MobilePaymentUiState(
    val step: MobileStep = MobileStep.SELECTION,
    val searchQuery: String = "",
    val manualDigits: String = "",
    val catalogState: UiState<MobilePaymentCatalog> = UiState.Loading
) {
    val myNumber: String
        get() = (catalogState as? UiState.Success)?.data?.myNumber ?: DemoConfig.MY_NUMBER
    val filteredLastPayments: List<MobileLastPayment>
        get() {
            val list = (catalogState as? UiState.Success)?.data?.lastPayments.orEmpty()
            val q = searchQuery.trim()
            if (q.isEmpty()) return list
            val qDigits = q.filter(Char::isDigit)
            return list.filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                        item.phone.contains(q, ignoreCase = true) ||
                        (qDigits.isNotEmpty() && item.phone.filter(Char::isDigit).contains(qDigits))
            }
        }
    val groupedContacts: List<MobileContactGroup>
        get() {
            val list = (catalogState as? UiState.Success)?.data?.contacts.orEmpty()
            val q = searchQuery.trim()
            val qDigits = q.filter(Char::isDigit)
            val filtered = if (q.isEmpty()) {
                list
            } else {
                list.filter { contact ->
                    contact.name.contains(q, ignoreCase = true) ||
                            (qDigits.isNotEmpty() && contact.phone.filter(Char::isDigit).contains(qDigits))
                }
            }
            return filtered
                .groupBy { contact ->
                    val first = contact.name.trim().firstOrNull()
                    if (first != null && first.isLetter()) first.uppercaseChar().toString() else "+"
                }
                .toSortedMap { a, b ->
                    when {
                        a == "+" && b == "+" -> 0
                        a == "+" -> -1
                        b == "+" -> 1
                        else -> a.compareTo(b, ignoreCase = true)
                    }
                }
                .map { (header, items) ->
                    MobileContactGroup(
                        header = header,
                        contacts = items.sortedBy { it.name.lowercase() }
                    )
                }
        }
    val isManualNumberValid: Boolean
        get() = manualDigits.length == REQUIRED_DIGITS
    val fullManualPhone: String
        get() = "+994${normalizePhone(manualDigits)}"
    companion object {
        const val REQUIRED_DIGITS = 9
    }
}