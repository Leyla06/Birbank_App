package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.MobilePaymentRepository
import javax.inject.Inject

class RecordMobilePaymentUseCase @Inject constructor(
    private val repository: MobilePaymentRepository
) {
    suspend operator fun invoke(userPhone: String, targetPhone: String, title: String) {
        repository.recordMobilePayment(
            userPhone = userPhone,
            targetPhone = targetPhone,
            title = title
        )
    }
}