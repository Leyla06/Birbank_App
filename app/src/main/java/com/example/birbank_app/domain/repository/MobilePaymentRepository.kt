package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.MobilePaymentCatalog
import kotlinx.coroutines.flow.Flow

interface MobilePaymentRepository {
    fun observeMobilePaymentCatalog(userPhone: String): Flow<MobilePaymentCatalog>
    suspend fun recordMobilePayment(userPhone: String, targetPhone: String, title: String)
}