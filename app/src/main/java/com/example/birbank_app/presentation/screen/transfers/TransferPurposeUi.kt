package com.example.birbank_app.presentation.screen.transfers

import androidx.annotation.StringRes
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.TransferPurpose

data class TransferPurposeUi(
    val type: TransferPurpose,
    @StringRes val label: Int
)
fun TransferPurpose.toUi(): TransferPurposeUi = when (this) {
    TransferPurpose.DEBT_PAYMENT -> TransferPurposeUi(this, R.string.transfer_purpose_debt)
    TransferPurpose.FAMILY_SUPPORT -> TransferPurposeUi(this, R.string.transfer_purpose_family)
    TransferPurpose.GIFT -> TransferPurposeUi(this, R.string.transfer_purpose_gift)
    TransferPurpose.RENT -> TransferPurposeUi(this, R.string.transfer_purpose_rent)
    TransferPurpose.OTHER -> TransferPurposeUi(this, R.string.transfer_purpose_other)
}
val transferPurposes: List<TransferPurposeUi> = TransferPurpose.entries.map { it.toUi() }
