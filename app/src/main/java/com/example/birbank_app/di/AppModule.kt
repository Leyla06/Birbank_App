package com.example.birbank_app.di

import com.example.birbank_app.data.remote.api.CurrencyApiService
import com.example.birbank_app.data.repository.AuthRepositoryImpl
import com.example.birbank_app.data.repository.BenefitsRepositoryImpl
import com.example.birbank_app.data.repository.CardRepositoryImpl
import com.example.birbank_app.data.repository.ContactsRepositoryImpl
import com.example.birbank_app.data.repository.CurrencyRepositoryImpl
import com.example.birbank_app.data.repository.EdvRepositoryImpl
import com.example.birbank_app.data.repository.HomeRepositoryImpl
import com.example.birbank_app.data.repository.LoanRepositoryImpl
import com.example.birbank_app.data.repository.MobilePaymentRepositoryImpl
import com.example.birbank_app.data.repository.PartnersRepositoryImpl
import com.example.birbank_app.data.repository.QueueRepositoryImpl
import com.example.birbank_app.data.repository.RecipientRepositoryImpl
import com.example.birbank_app.data.repository.SessionRepositoryImpl
import com.example.birbank_app.data.repository.SettingsRepositoryImpl
import com.example.birbank_app.data.repository.TransactionRepositoryImpl
import com.example.birbank_app.data.repository.TransferRepositoryImpl
import com.example.birbank_app.data.repository.UserRepositoryImpl
import com.example.birbank_app.domain.repository.AuthRepository
import com.example.birbank_app.domain.repository.BenefitsRepository
import com.example.birbank_app.domain.repository.CardRepository
import com.example.birbank_app.domain.repository.ContactsRepository
import com.example.birbank_app.domain.repository.CurrencyRepository
import com.example.birbank_app.domain.repository.EdvRepository
import com.example.birbank_app.domain.repository.HomeRepository
import com.example.birbank_app.domain.repository.LoanRepository
import com.example.birbank_app.domain.repository.MobilePaymentRepository
import com.example.birbank_app.domain.repository.PartnersRepository
import com.example.birbank_app.domain.repository.QueueRepository
import com.example.birbank_app.domain.repository.RecipientRepository
import com.example.birbank_app.domain.repository.SessionRepository
import com.example.birbank_app.domain.repository.SettingsRepository
import com.example.birbank_app.domain.repository.TransactionRepository
import com.example.birbank_app.domain.repository.TransferRepository
import com.example.birbank_app.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds @Singleton
    abstract fun bindCardRepository(impl: CardRepositoryImpl): CardRepository

    @Binds @Singleton
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds @Singleton
    abstract fun bindTransferRepository(impl: TransferRepositoryImpl): TransferRepository

    @Binds @Singleton
    abstract fun bindRecipientRepository(impl: RecipientRepositoryImpl): RecipientRepository

    @Binds @Singleton
    abstract fun bindHomeRepository(impl: HomeRepositoryImpl): HomeRepository

    @Binds @Singleton
    abstract fun bindBenefitsRepository(impl: BenefitsRepositoryImpl): BenefitsRepository

    @Binds @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds @Singleton
    abstract fun bindContactsRepository(impl: ContactsRepositoryImpl): ContactsRepository

    @Binds @Singleton
    abstract fun bindMobilePaymentRepository(impl: MobilePaymentRepositoryImpl): MobilePaymentRepository

    @Binds @Singleton
    abstract fun bindCurrencyRepository(impl: CurrencyRepositoryImpl): CurrencyRepository

    @Binds @Singleton
    abstract fun bindPartnersRepository(impl: PartnersRepositoryImpl): PartnersRepository

    @Binds @Singleton
    abstract fun bindEdvRepository(impl: EdvRepositoryImpl): EdvRepository

    @Binds @Singleton
    abstract fun bindLoanRepository(impl: LoanRepositoryImpl): LoanRepository

    companion object {
        @Provides
        @Singleton
        fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

        @Provides
        @Singleton
        fun provideQueueRepository(
            firestore: FirebaseFirestore
        ): QueueRepository = QueueRepositoryImpl(firestore)
    }

}