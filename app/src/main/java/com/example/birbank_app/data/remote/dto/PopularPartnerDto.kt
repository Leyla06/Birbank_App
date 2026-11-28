package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class PopularPartnerDto(
    @DocumentId val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val order: Int = 0
)