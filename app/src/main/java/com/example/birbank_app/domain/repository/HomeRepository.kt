package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun observeLoans(phoneNumber: String): Flow<List<Loan>>
    fun observeMobileNumbers(phoneNumber: String): Flow<List<MobileNumber>>
    suspend fun getMarketProducts(): List<MarketProduct>
    suspend fun addMobileNumber(phoneNumber: String, number: String, name: String)
}