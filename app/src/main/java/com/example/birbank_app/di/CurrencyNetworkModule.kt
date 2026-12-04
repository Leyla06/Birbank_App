package com.example.birbank_app.di

import com.example.birbank_app.data.remote.api.CurrencyApiService
import com.example.birbank_app.data.repository.CurrencyRepositoryImpl
import com.example.birbank_app.domain.repository.CurrencyRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CurrencyNetworkModule {
    @Provides
    @Singleton
    @Named("currency")
    fun provideCurrencyRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    @Provides
    @Singleton
    fun provideCurrencyApiService(
        @Named("currency") retrofit: Retrofit
    ): CurrencyApiService {
        return retrofit.create(CurrencyApiService::class.java)
    }
    @Provides
    @Singleton
    fun provideCurrencyRepository(
        apiService: CurrencyApiService
    ): CurrencyRepository {
        return CurrencyRepositoryImpl(apiService)
    }
}