package com.example.birbank_app.presentation.screen.loan

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.CashLoanTerms
import com.example.birbank_app.domain.repository.LoanRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class CashLoanUiState(
    val amount: Int = CashLoanTerms.MAX_AMOUNT,
    val months: Int = CashLoanTerms.PERIODS.first(),
    val insured: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    @StringRes val error: Int? = null
) {
    val monthlyPayment: Double get() = CashLoanTerms.monthlyPayment(amount, months)
    val receivedAmount: Double get() = CashLoanTerms.receivedAmount(amount, insured)
}

@HiltViewModel
class CashLoanViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LoanRepository
) : BaseViewModel<CashLoanUiState>(CashLoanUiState()) {
    private val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    fun onAmountChanged(amount: Int) = updateState { it.copy(amount = amount) }
    fun onPeriodSelected(months: Int) = updateState { it.copy(months = months) }
    fun onInsuranceChanged(insured: Boolean) = updateState { it.copy(insured = insured) }
    fun onContinue() {
        if (currentState.isSaving || currentState.isSaved) return
        updateState { it.copy(isSaving = true, error = null) }
        launchSafe(
            onError = { updateState { s -> s.copy(isSaving = false, error = R.string.generic_error) } }
        ) {
            repository.createCashLoan(
                phone,
                currentState.amount.toDouble(),
                currentState.monthlyPayment
            )
            updateState { it.copy(isSaving = false, isSaved = true) }
        }
    }
}