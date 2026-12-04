package com.example.birbank_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CurrencyRatesDto(
    @SerializedName("date")
    val date: String,
    @SerializedName("azn")
    val azn: Map<String, Double>
)