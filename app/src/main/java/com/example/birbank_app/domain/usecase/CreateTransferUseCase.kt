package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.Transfer
import com.example.birbank_app.domain.repository.RecipientRepository
import com.example.birbank_app.domain.repository.TransferRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class CreateTransferUseCase @Inject constructor(
    private val transferRepository: TransferRepository,
    private val recipientRepository: RecipientRepository
) {
    suspend operator fun invoke(transfer: Transfer): Result<String> {
        if (transfer.amountMinor <= 0L ||
            transfer.recipient.isBlank() ||
            transfer.senderPhone.isBlank() ||
            transfer.sourceCardId.isBlank()
        ) {
            return Result.failure(IllegalArgumentException("Yanlış köçürmə məlumatı"))
        }
        val result = transferRepository.createTransfer(transfer)
        if (result.isSuccess) {
            try {
                recipientRepository.saveFrequentRecipient(
                    phoneNumber = transfer.senderPhone,
                    recipient = Recipient(
                        id = transfer.recipient,
                        name = null,
                        target = transfer.recipient,
                        type = transfer.recipientType
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        return result
    }
}