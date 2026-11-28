package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class BenefitBannerDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val buttonText: String = "",
    val imageUrl: String = "",
    val colorStart: String = "",
    val order: Int = 0
)