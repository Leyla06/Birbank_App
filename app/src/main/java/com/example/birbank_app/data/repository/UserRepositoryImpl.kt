package com.example.birbank_app.data.repository

import com.example.birbank_app.data.remote.dataSource.UserRemoteDataSource
import com.example.birbank_app.domain.model.UserProfile
import com.example.birbank_app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(private val remote: UserRemoteDataSource)
    : UserRepository {
    override suspend fun createUserIfNotExists(phoneNumber: String) =
        remote.createIfNotExists(phoneNumber)
    override suspend fun getFullName(phoneNumber: String): String? =
        remote.getFullName(phoneNumber)
    override fun observeProfile(phone: String): Flow<UserProfile> =
        remote.observeProfile(phone)
}