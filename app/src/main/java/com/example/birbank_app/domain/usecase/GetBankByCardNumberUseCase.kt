package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.BankBins
import com.example.birbank_app.domain.model.BankInfo
import javax.inject.Inject

class GetBankByCardNumberUseCase @Inject constructor() {
    operator fun invoke(cardNumber: String): BankInfo? = BankBins.find(cardNumber)
}