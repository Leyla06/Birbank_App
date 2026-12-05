package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.HomeRemoteDataSource
import com.example.birbank_app.domain.model.DuplicateMobileNumberException
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import com.example.birbank_app.domain.model.PhoneNumber
import com.example.birbank_app.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val remote: HomeRemoteDataSource
) : HomeRepository {
    override fun observeLoans(phoneNumber: String): Flow<List<Loan>> =
        remote.observeLoans(phoneNumber).map { list -> list.map { it.toDomain() } }
    override fun observeMobileNumbers(phoneNumber: String): Flow<List<MobileNumber>> =
        remote.observeMobileNumbers(phoneNumber).map { list -> list.map { it.toDomain() } }
    override suspend fun getMarketProducts(): List<MarketProduct> =
        remote.getMarketProducts().map { it.toDomain() }
    override suspend fun addMobileNumber(phoneNumber: String, number: String, name: String) {
        val added = withTimeoutOrNull(ADD_TIMEOUT_MS) {
            remote.addMobileNumber(phoneNumber, number, name, PhoneNumber.operatorOf(number))
        } ?: throw IOException("Adding the mobile number timed out")

        if (!added) throw DuplicateMobileNumberException()
    }
    private companion object {
        const val ADD_TIMEOUT_MS = 15_000L
    }
}