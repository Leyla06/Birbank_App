package com.example.birbank_app.data.remote.api

import com.example.birbank_app.data.remote.dto.CurrencyRatesDto
import retrofit2.http.GET

interface CurrencyApiService {
    @GET("currencies/azn.json")
    suspend fun getAznRates(): CurrencyRatesDto
}