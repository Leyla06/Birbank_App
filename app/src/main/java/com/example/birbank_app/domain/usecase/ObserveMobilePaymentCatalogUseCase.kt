package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.MobilePaymentCatalog
import com.example.birbank_app.domain.repository.MobilePaymentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMobilePaymentCatalogUseCase @Inject constructor(
    private val repository: MobilePaymentRepository
) {
    operator fun invoke(userPhone: String): Flow<MobilePaymentCatalog> =
        repository.observeMobilePaymentCatalog(userPhone)
}