package com.example.birbank_app.data.repository

import com.example.birbank_app.core.DemoConfig
import com.example.birbank_app.core.suspendRunCatching
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.MobileLastPayment
import com.example.birbank_app.domain.model.MobilePaymentCatalog
import com.example.birbank_app.domain.model.PhoneNumber.normalizePhone
import com.example.birbank_app.domain.repository.ContactsRepository
import com.example.birbank_app.domain.repository.MobilePaymentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MobilePaymentRepositoryImpl @Inject constructor(
    private val contactsRepository: ContactsRepository
) : MobilePaymentRepository {

    private val lastPaymentsByUser = MutableStateFlow(
        mapOf(
            "default" to listOf(
                MobileLastPayment(
                    id = "lp_1",
                    title = "",
                    phone = DemoConfig.LAST_PAID_NUMBER,
                    lastPaidAtMillis = 1_700_000_000_000L
                )
            )
        )
    )
    private val contactsFlow: Flow<List<Contact>> = flow {
        val loaded = suspendRunCatching { contactsRepository.getContacts() }.getOrDefault(emptyList())
        emit(loaded)
    }

    override fun observeMobilePaymentCatalog(userPhone: String): Flow<MobilePaymentCatalog> {
        val key = userPhone.ifBlank { "default" }
        val resolvedMyNumber =
            if (userPhone.isBlank()) DemoConfig.MY_NUMBER else normalizePhoneWithPlus(userPhone)
        return combine(
            lastPaymentsByUser,
            contactsFlow
        ) { paymentsMap, contacts ->
            val userPayments = paymentsMap[key] ?: paymentsMap["default"].orEmpty()
            MobilePaymentCatalog(
                myNumber = resolvedMyNumber,
                lastPayments = userPayments.sortedByDescending { it.lastPaidAtMillis },
                contacts = contacts
            )
        }
    }

    override suspend fun recordMobilePayment(
        userPhone: String,
        targetPhone: String,
        title: String
    ) {
        val key = userPhone.ifBlank { "default" }
        val normalizedTarget = normalizePhoneWithPlus(targetPhone)
        val now = System.currentTimeMillis()

        lastPaymentsByUser.update { currentMap ->
            val existing = currentMap[key] ?: currentMap["default"].orEmpty()
            val matchedTitle = title.ifBlank {
                existing.firstOrNull { normalizePhoneWithPlus(it.phone) == normalizedTarget }?.title.orEmpty()
            }
            val filtered = existing.filterNot { normalizePhoneWithPlus(it.phone) == normalizedTarget }
            val updatedList = listOf(
                MobileLastPayment(
                    id = "lp_$now",
                    title = matchedTitle,
                    phone = normalizedTarget,
                    lastPaidAtMillis = now
                )
            ) + filtered

            currentMap + (key to updatedList)
        }
    }

    private fun normalizePhoneWithPlus(raw: String): String {
        val digits = normalizePhone(raw).filter(Char::isDigit)
        return when {
            digits.isEmpty() -> ""
            digits.startsWith("994") -> "+$digits"
            digits.length == 9 -> "+994$digits"
            else -> "+$digits"
        }
    }
}