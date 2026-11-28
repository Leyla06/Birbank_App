package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.HomeRemoteDataSource
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import com.example.birbank_app.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val remote: HomeRemoteDataSource
) : HomeRepository {

    override fun observeCards(phoneNumber: String): Flow<List<BankCard>> =
        remote.observeCards(phoneNumber).map { list -> list.map { it.toDomain() } }

    override fun observeLoans(phoneNumber: String): Flow<List<Loan>> =
        remote.observeLoans(phoneNumber).map { list -> list.map { it.toDomain() } }

    override fun observeMobileNumbers(phoneNumber: String): Flow<List<MobileNumber>> =
        remote.observeMobileNumbers(phoneNumber).map { list -> list.map { it.toDomain() } }

    override suspend fun getMarketProducts(): List<MarketProduct> =
        remote.getMarketProducts().map { it.toDomain() }
}