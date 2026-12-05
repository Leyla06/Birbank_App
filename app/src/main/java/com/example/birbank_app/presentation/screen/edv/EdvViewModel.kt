package com.example.birbank_app.presentation.screen.edv

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.domain.model.EdvAccount
import com.example.birbank_app.domain.model.EdvReceipt
import com.example.birbank_app.domain.model.refundedTotal
import com.example.birbank_app.domain.repository.EdvRepository
import com.example.birbank_app.domain.usecase.ObserveEdvAccountUseCase
import com.example.birbank_app.domain.usecase.ObserveEdvReceiptsUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import java.util.Calendar
import javax.inject.Inject

data class EdvUiState(
    val account: UiState<EdvAccount> = UiState.Loading,
    val receipts: UiState<List<EdvReceipt>> = UiState.Loading,
    val amountsVisible: Boolean = true,
    @StringRes val actionError: Int? = null
) {
    private val allReceipts get() = receipts.dataOrNull.orEmpty()
    val balance: Double get() = allReceipts.refundedTotal()
    val pendingTotal: Double get() = allReceipts.filter { it.isPending }.sumOf { it.amount }
    val latestReceipt: EdvReceipt? get() = allReceipts.firstOrNull()
    val earnedLastMonth: Double
        get() {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val thisMonthStart = calendar.timeInMillis
            calendar.add(Calendar.MONTH, -1)
            val lastMonthStart = calendar.timeInMillis
            return allReceipts
                .filter { !it.isPending }
                .filter { it.createdAtMillis >= lastMonthStart && it.createdAtMillis < thisMonthStart }
                .sumOf { it.amount }
        }
}

@HiltViewModel
class EdvViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeAccount: ObserveEdvAccountUseCase,
    observeReceipts: ObserveEdvReceiptsUseCase,
    private val repository: EdvRepository
) : BaseViewModel<EdvUiState>(EdvUiState()) {
    private val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()

    init {
        observeAccount(phone).collectUiState(R.string.edv_load_error) { copy(account = it) }
        observeReceipts(phone).collectUiState(R.string.edv_load_error) { copy(receipts = it) }
        save {
            if (!observeAccount(phone).first().isJoined) repository.setJoined(phone, true)
        }
    }

    fun toggleAmounts() = updateState { it.copy(amountsVisible = !it.amountsVisible) }

    fun onAutoAddChanged(enabled: Boolean) {
        save { repository.setAutoAddReceipts(phone, enabled) }
    }

    fun onHideOnHomeChanged(hidden: Boolean) {
        save { repository.setHiddenOnHome(phone, hidden) }
    }

    fun onFiscalIdSaved(fiscalId: String) {
        save { repository.saveFiscalId(phone, fiscalId.trim()) }
    }

    fun logOut() {
        save { repository.setJoined(phone, false) }
    }

    fun onErrorShown() = updateState { it.copy(actionError = null) }

    private fun save(block: suspend () -> Unit) {
        launchSafe(
            onError = { updateState { s -> s.copy(actionError = R.string.generic_error) } }
        ) { block() }
    }
}