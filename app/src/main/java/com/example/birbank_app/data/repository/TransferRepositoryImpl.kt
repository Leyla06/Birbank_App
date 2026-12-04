package com.example.birbank_app.data.repository

import com.example.birbank_app.data.remote.dataSource.TransferRemoteDataSource
import com.example.birbank_app.data.remote.dto.TransferOutcome
import com.example.birbank_app.data.remote.dto.TransferResponse
import com.example.birbank_app.domain.model.CardNotFoundException
import com.example.birbank_app.domain.model.CurrencyMismatchException
import com.example.birbank_app.domain.model.InsufficientFundsException
import com.example.birbank_app.domain.model.Transfer
import com.example.birbank_app.domain.repository.TransferRepository
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class TransferRepositoryImpl @Inject constructor(
    private val remote: TransferRemoteDataSource
) : TransferRepository {

    override suspend fun createTransfer(transfer: Transfer): Result<String> =
        try {
            withTimeout(TIMEOUT_MS) { remote.createTransfer(transfer) }.toResult()
        } catch (e: TimeoutCancellationException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    private fun TransferResponse.toResult(): Result<String> = when (outcome) {
        TransferOutcome.SUCCESS -> Result.success(transferId)
        TransferOutcome.CARD_NOT_FOUND -> Result.failure(CardNotFoundException())
        TransferOutcome.CURRENCY_MISMATCH -> Result.failure(CurrencyMismatchException())
        TransferOutcome.INSUFFICIENT_FUNDS -> Result.failure(InsufficientFundsException())
    }
    private companion object {
        const val TIMEOUT_MS = 15_000L
    }
}