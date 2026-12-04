package com.example.birbank_app.domain.model

data class TransferValidation(
    val currencyMismatch: Boolean = false,
    val insufficientFunds: Boolean = false,
    val canTransfer: Boolean = false
) {
    companion object {
        fun of(card: BankCard?, amountMinor: Long, currency: TransferCurrency): TransferValidation {
            if (card == null) return TransferValidation()
            val currencyMismatch = !card.currency.equals(currency.name, ignoreCase = true)
            val insufficientFunds = !currencyMismatch && amountMinor > Math.round(card.balance * 100)
            return TransferValidation(
                currencyMismatch = currencyMismatch,
                insufficientFunds = insufficientFunds,
                canTransfer = amountMinor > 0 && !currencyMismatch && !insufficientFunds
            )
        }
    }
}