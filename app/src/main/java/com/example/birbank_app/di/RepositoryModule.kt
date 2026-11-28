package com.example.birbank_app.di

import com.example.birbank_app.data.repository.AuthRepositoryImpl
import com.example.birbank_app.data.repository.BenefitsRepositoryImpl
import com.example.birbank_app.data.repository.CardRepositoryImpl
import com.example.birbank_app.data.repository.HistoryRepositoryImpl
import com.example.birbank_app.data.repository.HomeRepositoryImpl
import com.example.birbank_app.data.repository.RecipientRepositoryImpl
import com.example.birbank_app.data.repository.SessionRepositoryImpl
import com.example.birbank_app.data.repository.TransferRepositoryImpl
import com.example.birbank_app.data.repository.UserRepositoryImpl
import com.example.birbank_app.domain.repository.AuthRepository
import com.example.birbank_app.domain.repository.BenefitsRepository
import com.example.birbank_app.domain.repository.CardRepository
import com.example.birbank_app.domain.repository.HistoryRepository
import com.example.birbank_app.domain.repository.HomeRepository
import com.example.birbank_app.domain.repository.RecipientRepository
import com.example.birbank_app.domain.repository.SessionRepository
import com.example.birbank_app.domain.repository.TransferRepository
import com.example.birbank_app.domain.repository.UserRepository
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import dagger.Binds


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds @Singleton
    abstract fun bindHomeRepository(impl: HomeRepositoryImpl): HomeRepository

    @Binds @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds @Singleton
    abstract fun bindTransferRepository(impl: TransferRepositoryImpl): TransferRepository

    @Binds @Singleton
    abstract fun bindRecipientRepository(impl: RecipientRepositoryImpl): RecipientRepository

    @Binds @Singleton
    abstract fun bindCardRepository(impl: CardRepositoryImpl): CardRepository

    @Binds @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    @Binds @Singleton
    abstract fun bindBenefitsRepository(impl: BenefitsRepositoryImpl): BenefitsRepository
}